package command;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import cli.ShellContext;
import model.*;

public class TreeCommand implements Command {
    private final int maxDepth;

    public TreeCommand(int maxDepth) {
        this.maxDepth = maxDepth;
    }

    @Override
    public void execute(ShellContext context) throws Exception {
        // 1. 建立 DirectoryNode，loadChildren()
        DirectoryNode rootDir = new DirectoryNode(context.getCurrentDirectory());
        rootDir.loadChildren();
        // 2. 印出根目錄名稱
        System.out.println(rootDir.getName() + "/");
        // 3. 呼叫遞迴方法：printChildren(node, prefix = "", depth = 1, context)
        printChildren(rootDir, "", 1, context);
    }

    private void printChildren(DirectoryNode dir, String prefix, int depth, ShellContext context) {
        // 1. 取得子節點，複製到新 List（getChildren 是唯讀的）
        List<FileSystemNode> childList = new ArrayList<>(dir.getChildren());
        // 2. 移除垃圾桶，並排序
        childList.removeIf(node -> node.getPath().equals(context.getTrashDirectory())); 
                  // 資料夾在前、再依名稱排序（不分大小寫）
        childList.sort(Comparator.comparing(FileSystemNode::isDirectory).reversed().thenComparing(FileSystemNode::getName, String.CASE_INSENSITIVE_ORDER)); 
        // 3. 逐一處理：用索引判斷是不是最後一個
        // 4. 印出 prefix + 連接符號 + 名稱
        // 5. 如果是資料夾且 depth < maxDepth -> 遞迴，傳入新前綴與 depth + 1
        for (int i = 0; i < childList.size(); i++) {
            FileSystemNode current = childList.get(i);
            boolean isLast = (i == childList.size() - 1);
            String nodeName = (current.isDirectory())
                              ? current.getName() + "/"
                              : current.getName();
            System.out.println(prefix + (isLast ? "└── " : "├── ") + nodeName);
            if (current.isDirectory() && depth < maxDepth) {
                String newPrefix = prefix + (isLast ? "    " : "│   ");
                printChildren((DirectoryNode) current, newPrefix, depth + 1, context);
            }
        }
    }
}