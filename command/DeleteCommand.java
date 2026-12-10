package command;

import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import cli.ShellContext;

public class DeleteCommand implements Command {
    private final String target;
    private Path from, trashPath;

    public DeleteCommand(String target) {
        this.target = target;
    }
    @Override
    public void execute(ShellContext context) throws Exception {
        Path current = context.getCurrentDirectory();
        Path trashDir = context.getTrashDirectory();
        // 1. Path resolve + exceptions to check
        Path targetPath = (from != null) // redo 時沿用 from
        ? from 
        : current.resolve(target).normalize();
        if (!Files.exists(targetPath)) {      // 目標不存在
            throw new IllegalArgumentException("Target does not exist: " + target);
        }
        if (current.startsWith(targetPath)) { // 目前位置在目標之內
            throw new IllegalArgumentException("Cannot delete the current directory or its parent: " + target);
        }
        if(targetPath.startsWith(trashDir) || trashDir.startsWith(targetPath)){  // 目標是垃圾桶、在垃圾桶裡，或包含垃圾桶
            throw new IllegalArgumentException("Cannot delete the trash directory or a directory containing it: " + target);
        }
        try { // 建立垃圾桶資料夾
            Files.createDirectories(trashDir);
        } catch (IOException e) {    // 垃圾桶資料夾建立失敗
            throw new IllegalArgumentException("Cannot create trash directory: " + e.getMessage(), e);
        }
        Path trash = trashDir.resolve(System.currentTimeMillis() + "_" + targetPath.getFileName());
        if (Files.exists(trash)){ // trashPath 已存在
            throw new IllegalArgumentException("Trash entry already exists: " + trash);
        }
        // 3. Files.move()
        try {
            Files.move(targetPath, trash);
        } catch (DirectoryNotEmptyException e) {
            throw new IllegalArgumentException("Cannot delete a non-empty directory on a different drive than the trash: " + target);
        } catch (FileSystemException e) {
            throw new IllegalArgumentException("Cannot delete " + target + ": " + e.getMessage());
        }
        // 4. 成功後才記錄
        from = targetPath;
        trashPath = trash;      // 成功後才存
        System.out.println("Deleted: " + target);
    }

    @Override 
    public boolean isUndoable() { return true; }
    
    @Override 
    public void undo(ShellContext context) throws Exception {
        // 1. trashPath == null
        if (trashPath == null){
            throw new IllegalStateException("Nothing was deleted.");
        }
        // 2. trashPath 不存在
        if (!Files.exists(trashPath)){
            throw new IllegalStateException("Item is no longer in the trash: " + trashPath);
        }
        // 3. from 已存在
        if (Files.exists(from)){
            throw new IllegalStateException("Original location is occupied: " + from);
        }
        // 4. from 的父資料夾不存在
        Path parent = from.getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new IllegalStateException("Original folder no longer exists: " + parent);
        }
        // 5. 目前位置在 trashPath 之內
        Path current = context.getCurrentDirectory();
        if (current.startsWith(trashPath)){
            throw new IllegalStateException("You are inside the trashed item.");
        }
        // 6. Files.move(trashPath, from)，catch 兩種例外都丟 IllegalStateException
        try {
            Files.move(trashPath, from);
        } catch (DirectoryNotEmptyException e) {
            throw new IllegalStateException("Cannot restore a non-empty directory across drives: " + trashPath);
        } catch (FileSystemException e) {
            throw new IllegalStateException("Cannot restore item: " + e.getMessage());
        }
        // 7. 印出 "Restored: " + from
        System.out.println("Restored: " + from);
    }
}
