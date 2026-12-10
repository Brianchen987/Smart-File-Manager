package command;

import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import cli.ShellContext;

public class CopyCommand implements Command {
    private final String source, dest;
    private Path from, to;

    public CopyCommand(String source, String dest) {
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
        if (Files.isDirectory(sourcePath)) {
            throw new IllegalArgumentException("Copying directories is not supported: " + source);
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
        if (Files.exists(actualTo)){          // 實際目標已存在
            throw new IllegalArgumentException("Destination already exists: " + actualTo);
        }
        Path parent = actualTo.getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new IllegalArgumentException("Destination directory does not exist: " + dest);
        }
        // 3. Files.copy()
        try {
            Files.copy(sourcePath, actualTo);
        } catch (FileSystemException e) {
            throw new IllegalArgumentException("Cannot copy " + source + ": " + e.getMessage());
        }
        // 4. 成功後才記錄
        from = sourcePath;
        to = actualTo;
        System.out.println("Copied: " + source + " -> " + dest);
    }

    @Override 
    public boolean isUndoable() { return true; }
    
    @Override 
    public void undo(ShellContext context) throws Exception {
        // 1. to == null
        if(to == null){
            throw new IllegalStateException("Nothing was copied.");
        }
        // 2. to 不存在
        if(!Files.exists(to)){
            throw new IllegalStateException("Item no longer exists at " + to);
        }
        // 3. to 不是 regular file
        if(!Files.isRegularFile(to)){
            throw new IllegalStateException("Item at " + to + " is not a regular file.");
        }
        // 4. Files.delete()
        try {
            Files.delete(to);
        }catch (FileSystemException e) {
            throw new IllegalStateException("Cannot delete copied item: " + e.getMessage());
        }
        // 5. 印出 "Removed: " + ...
        System.out.println("Removed: " + to + " (copied from: " + from + ")");
    }
}
