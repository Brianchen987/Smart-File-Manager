package command;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import cli.ShellContext;
import model.*;

public class ListCommand implements Command{
    @Override 
    public void execute(ShellContext context) throws Exception{
        Path currentPath = context.getCurrentDirectory();
        DirectoryNode currentDir = new DirectoryNode(currentPath);

        currentDir.loadChildren();
        // getChildren() is unmodifiable, so filter a copy instead.
        List<FileSystemNode> visibleChildren = new ArrayList<>(currentDir.getChildren());
        // Hide only the trash directory itself, not same-named folders elsewhere.
        visibleChildren.removeIf(node -> node.getPath().equals(context.getTrashDirectory()));
        // Check emptiness after filtering so a trash-only directory appears empty.
        if (visibleChildren.isEmpty()) {
            System.out.println("(empty directory)");
            return;
        }
        System.out.printf("%-6s %12s   %s%n", "TYPE", "SIZE (Bytes)", "NAME");
        System.out.println("----------------------------------------");
        for (FileSystemNode node : visibleChildren) {
            String type = node.isDirectory() ? "[DIR]" : "[FILE]";
            long size = node.getSize();
            String name = node.getName();
            
            System.out.printf("%-6s %12d   %s%n", type, size, name);
        }
    }
}
