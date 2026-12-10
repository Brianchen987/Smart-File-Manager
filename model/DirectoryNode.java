package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class DirectoryNode extends FileSystemNode{
    private List<FileSystemNode> children = new ArrayList<>();

    public DirectoryNode(Path path){
        super(path);
    }
    public void loadChildren(){
        children.clear();
        try(Stream<Path> stream = Files.list(path)){
            stream.forEach(childPath -> {
                if (Files.isDirectory(childPath)) {
                    DirectoryNode subDir = new DirectoryNode(childPath);
                    subDir.loadChildren();
                    children.add(subDir);
                } else {
                    children.add(new RegularFile(childPath));
                }
            });
        } catch(IOException e){
            System.err.println("Failed to read directory: " + path);
        }
    }
    public List<FileSystemNode> getChildren() {
        return Collections.unmodifiableList(this.children);
    }
    
    @Override 
    public long getSize(){
        long total = 0;
        for(FileSystemNode child : children){
            total += child.getSize();
        }
        return total;
    }
    @Override 
    public boolean isDirectory(){
        return true;
    }
}
