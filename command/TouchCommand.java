package command;

import java.nio.file.Files;
import java.nio.file.Path;
import cli.ShellContext;

public class TouchCommand implements Command {
    private final String target;
    private Path createdPath;
    
    public TouchCommand(String target) {
        this.target = target;
    }
    @Override
    public void execute(ShellContext context) throws Exception {
        // 1. resolve + normalize (redo condition check)
        Path targetPath = (createdPath != null)
                          ? createdPath
                          : context.getCurrentDirectory().resolve(target).normalize();

        // 2. 已存在 -> 丟 IllegalArgumentException
        if(Files.exists(targetPath)){
            throw new IllegalArgumentException("File already exists: " + target);
        }
        
        // 3. 避免 parent path does not exist
        Path parent = targetPath.getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new IllegalArgumentException("Parent directory does not exist: " + target);
        }
        Files.createFile(targetPath);

        // 4. 印出 "Created file: " + target
        System.out.println("Created file: " + target);

        // 5. 記錄 createdPath
        createdPath = targetPath;
    }

    @Override 
    public boolean isUndoable() { return true; }
    
    @Override 
    public void undo(ShellContext context) throws Exception {
        if (createdPath == null || !Files.exists(createdPath)) {
            throw new IllegalStateException("File does not exist: " + createdPath);
        }

        Files.delete(createdPath);
        System.out.println("Deleted file: " + createdPath.getFileName());
    }
}
