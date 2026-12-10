package cli;

import java.nio.file.Path;
import java.nio.file.Paths;

public class ShellContext {
    private Path currentDirectory;
    private final Path rootDirectory;
    public ShellContext(){
        this.currentDirectory = Paths.get("").toAbsolutePath().normalize();
        this.rootDirectory = this.currentDirectory;
    }
    public Path getCurrentDirectory() {
        return currentDirectory;
    }
    public Path getRootDirectory(){
        return rootDirectory;
    }
    public Path getTrashDirectory(){
        return rootDirectory.resolve(".smartfm_trash");
    }
    public void setCurrentDirectory(Path currentDirectory) {
        this.currentDirectory = currentDirectory;
    }
}
