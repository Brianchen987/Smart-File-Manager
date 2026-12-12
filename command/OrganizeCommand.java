package command;

import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import cli.ShellContext;
import model.RegularFile;
import strategy.OrganizationStrategy;

public class OrganizeCommand implements Command {
    private final OrganizationStrategy strategy;
    private Map<Path, Path> moves;                           // 原路徑 → 新路徑；第一次成功前是 null
    private final List<Path> createdDirs = new ArrayList<>(); // 「最近一次執行」新建的分類資料夾

    public OrganizeCommand(OrganizationStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public void execute(ShellContext context) throws Exception {
        Map<Path, Path> plan = (moves != null) ? moves : buildPlan(context.getCurrentDirectory());
        Map<Path, Path> done = applyPlan(plan);
        if (done.isEmpty()) { 
            throw new IllegalArgumentException("Nothing to organize.");
        }
        moves = done;
        // 印出摘要：Organized N file(s) into M folder(s).
        long folders = done.values().stream().map(Path::getParent).distinct().count();
        System.out.println("Organized " + done.size() + " file(s) into " + folders + " folder(s).");
    }

    // 掃描目前資料夾，產生搬移計畫。只讀取，不改動檔案系統。
    private Map<Path, Path> buildPlan(Path dir) throws IOException {
        Map<Path, Path> plan = new LinkedHashMap<>();
        try (Stream<Path> stream = Files.list(dir)) {
            List<Path> children = stream.sorted().collect(Collectors.toList());
            
            for (Path path : children) {
                if (!Files.isRegularFile(path)) {
                    continue;
                }

                String category = strategy.resolveCategory(new RegularFile(path));
                Path categoryDir = dir.resolve(category);
                
                if (Files.exists(categoryDir) && !Files.isDirectory(categoryDir)) {
                    System.out.println("Skipped: " + path + " (category name is occupied by a file)");
                    continue;
                }
                
                Path target = categoryDir.resolve(path.getFileName());
                if (Files.exists(target)) {
                    System.out.println("Skipped: " + path + " (destination already exists)");
                    continue;
                }
                
                plan.put(path, target); // 通過所有檢查，加進計畫
            }
        }
        return plan;
    }

    // 依計畫搬移，回傳「實際成功」的那些。第一次與 redo 共用。
    private Map<Path, Path> applyPlan(Map<Path, Path> plan) {
        createdDirs.clear();
        Map<Path, Path> done = new LinkedHashMap<>();
        // for (每一筆 from → to) {
        for (Map.Entry<Path, Path> entry : plan.entrySet()) {
            Path from = entry.getKey();      // 原路徑
            Path to   = entry.getValue();    // 新路徑
            Path parent = to.getParent();
        
            // 來源不存在或 to 已存在
            if (!Files.exists(from) || Files.exists(to)) {
                System.out.println("Skipped: " + from.getFileName() + " (source missing or destination exists)");
                continue;
            }
            try {
                if (!Files.exists(parent)) {        // parent 不存在
                    Files.createDirectory(parent);
                    createdDirs.add(parent);        // 建立成功才記錄
                } else if (!Files.isDirectory(parent)) {     // parent 存在但不是資料夾
                    System.out.println("Skipped: " + from.getFileName() + " (" + parent.getFileName() + " is not a folder)");
                    continue;
                }
                Files.move(from, to);
            } catch (IOException e) {
                System.out.println("Skipped: " + from.getFileName() + " (" + e.getMessage() + ")");
                continue;
            }

            done.put(from, to);
            System.out.println("Moved: " + from.getFileName() + " -> " + parent.getFileName() + "/" + to.getFileName());
        }
        // 收尾：createdDirs 裡沒有任何 done 檔案放進去的資料夾，嘗試刪除並移出清單
        for (Path dir : new ArrayList<>(createdDirs)) {
            boolean used = done.values().stream().anyMatch(t -> t.getParent().equals(dir));
            if (used) {
                continue;
            }
            try {
                Files.delete(dir);
                createdDirs.remove(dir);
            } catch (IOException e) {
                System.out.println("Note: could not remove empty folder " + dir.getFileName());
            }
        }
        return done;
    }

    @Override
    public boolean isUndoable() { return true; }

    @Override
    public void undo(ShellContext context) throws Exception {
        if (moves == null) {
            throw new IllegalStateException("Cannot undo: nothing was organized.");
        }
        validateUndo(context);
        // 反向走 moves：Files.move(to, from)
        for (Map.Entry<Path, Path> entry : moves.entrySet()) {
            Files.move(entry.getValue(), entry.getKey());    // 新路徑 → 原路徑
        }
        // 反向走 createdDirs：Files.delete；DirectoryNotEmptyException 就保留，不中斷
        for (Path dir : createdDirs) {
            try {
                Files.delete(dir);
            } catch (DirectoryNotEmptyException e) {
                System.out.println("Kept non-empty folder: " + dir.getFileName());
            } catch (IOException e) {
                System.out.println("Note: could not remove folder " + dir.getFileName());
            }
        }
        System.out.println("Restored " + moves.size() + " file(s).");
    }

    // 全部檢查通過才動手，避免只還原一半。第一個問題就丟出 IllegalStateException。
    private void validateUndo(ShellContext context) {
        // 對每一筆 (from → to)：
        for (Map.Entry<Path, Path> entry : moves.entrySet()) {
            Path from = entry.getKey();
            Path to   = entry.getValue();

            if (!Files.exists(to)) { // 目的地不存在
                throw new IllegalStateException("Cannot undo: item no longer exists at " + to); // 目的地已被刪掉
            }
            if (Files.exists(from)) { // 原路徑已存在
                throw new IllegalStateException("Cannot undo: original location is occupied: " + from); // 原路徑已被其他檔案佔用
            }
        }
        // 對每一個 createdDir：
        for (Path dir : createdDirs) {
            if (context.getCurrentDirectory().startsWith(dir)) { // 目前工作目錄在該資料夾內
                throw new IllegalStateException("Cannot undo: you are inside " + dir); // 不能刪掉自己所在的資料夾
            }
        }
    }
}