package model;

import java.nio.file.Path;

/**
 * 檔案系統節點的抽象基底類別 (Abstract Base Class)。
 * 代表 Composite Pattern 中的 Component，統一檔案與資料夾的共同介面。
 */
public abstract class FileSystemNode {
    // 使用 protected 讓繼承它的 RegularFile 和 DirectoryNode 可以直接存取這兩個欄位
    protected Path path;
    protected String name;

    // 建構子：初始化路徑並自動從 Path 萃取出檔案/資料夾名稱
    public FileSystemNode(Path path) {
        this.path = path;
        // getFileName() 會取得路徑最後一段的名稱 (例如 "/Users/alex/demo.txt" -> "demo.txt")
        this.name = (path.getFileName() != null) 
                    ? path.getFileName().toString() 
                    : path.toString();
    }

    // --- 具體方法 (Concrete Methods)：檔案與資料夾共用的行為 ---

    public Path getPath() {
        return this.path;
    }

    public String getName() {
        return this.name;
    }

    // --- 抽象方法 (Abstract Methods)：強迫子類別必須各自實作的行為 ---

    /**
     * 取得該節點佔用的空間大小 (單位：Bytes)。
     * - RegularFile 會直接回傳檔案大小。
     * - DirectoryNode 會遞迴加總所有子節點的大小。
     */
    public abstract long getSize();
    public abstract boolean isDirectory();
}