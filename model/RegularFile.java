package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class RegularFile extends FileSystemNode{
    public RegularFile(Path path){
        super(path);
    }
    @Override 
    public long getSize(){
        try {
            return Files.size(this.path);
        } catch (IOException e) {
            return 0L;
        }
    }
    @Override 
    public boolean isDirectory(){
        return false;
    }
}
