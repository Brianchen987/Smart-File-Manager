package command;

import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import cli.ShellContext;

public class MoveCommand implements Command {
    private final String source, dest;
    private Path from, to;

    public MoveCommand(String source, String dest) {
        this.source = source;
        this.dest = dest;
    }
    @Override
    public void execute(ShellContext context) throws Exception {
        Path current = context.getCurrentDirectory();
        // 1. Path resolve + exceptions to check
        Path sourcePath = (from != null) // redo 時沿用 from
                          ? from 
                          : current.resolve(source).normalize();
        if (!Files.exists(sourcePath)) {
            throw new IllegalArgumentException("Source does not exist: " + source);
        }
        if (current.startsWith(sourcePath)) {
            throw new IllegalArgumentException("Cannot move the current directory or its parent: " + source);
        }
        Path actualTo;
        if (to != null) { // redo 時沿用 to
            actualTo = to;
        } else {
            Path destPath = current.resolve(dest).normalize();
            actualTo = Files.isDirectory(destPath)
                    ? destPath.resolve(sourcePath.getFileName())
                    : destPath;
        }
        // 2. 目標檢查
        if (actualTo.equals(sourcePath)){     // 實際目標與來源是同一個路徑
            throw new IllegalArgumentException("Source and destination are the same: " + source);    
        }
        if (actualTo.startsWith(sourcePath)){ // 目前位置在來源之內
            throw new IllegalArgumentException("Cannot move a directory into itself: " + source);
        }
        if (Files.exists(actualTo)){          // 實際目標已存在
            throw new IllegalArgumentException("Destination already exists: " + dest);
        }
        Path parent = actualTo.getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new IllegalArgumentException("Destination directory does not exist: " + dest);
        }
        // 3. Files.move()
        try {
            Files.move(sourcePath, actualTo);
        } catch (DirectoryNotEmptyException e) {
            throw new IllegalArgumentException("Cannot move a non-empty directory across drives: " + source);
        } catch (FileSystemException e) {
            throw new IllegalArgumentException("Cannot move " + source + ": " + e.getMessage());
        }
        // 4. 成功後才記錄
        from = sourcePath;
        to = actualTo;
        System.out.println("Moved: " + source + " -> " + dest);
    }

    @Override 
    public boolean isUndoable() { return true; }
    
    @Override 
    public void undo(ShellContext context) throws Exception {
        // 1. to == null
        if (to == null){
            throw new IllegalStateException("Nothing was moved.");
        }
        // 2. to 不存在
        if (!Files.exists(to)){
            throw new IllegalStateException("Item no longer exists at " + to);
        }
        // 3. from 已存在（原位置被佔用）
        if (Files.exists(from)){
            throw new IllegalStateException("Original location is occupied: " + from);
        }
        // 4. from.getParent() 不存在
        Path parent = from.getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new IllegalStateException("Original folder no longer exists: " + parent);
        }
        // 5. 目前位置在 to 之內
        Path current = context.getCurrentDirectory();
        if(current.startsWith(to)){
            throw new IllegalStateException("Current directory is inside the moved item: " + to);
        }
        // 6. Files.move(to, from)，catch 方式跟 execute 一樣
        try {
            Files.move(to, from);
        } catch (DirectoryNotEmptyException e) {
            throw new IllegalStateException("Cannot move a non-empty directory across drives: " + to);
        } catch (FileSystemException e) {
            throw new IllegalStateException("Cannot move item back: " + e.getMessage());
        }
        // 7. 印出 "Moved back: " + ...
        System.out.println("Moved back: " + to + " -> " + from);
    }
}
