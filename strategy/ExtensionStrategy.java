package strategy;

import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import model.FileSystemNode;

/**
 * 依檔案副檔名進行分類的策略實作（Strategy Pattern）。
 * 將副檔名映射至對應的分類資料夾名稱，未定義的類型統一歸入 Others。
 */
public class ExtensionStrategy implements OrganizationStrategy {

    // 抽離分類名稱常數，避免多處硬編碼字串造成拼字錯誤
    private static final String CAT_IMAGES = "Images";
    private static final String CAT_DOCUMENTS = "Documents";
    private static final String CAT_CODE = "Code";
    private static final String CAT_OTHERS = "Others";

    // 查找表：小寫副檔名 -> 分類資料夾名稱（O(1) 查詢）
    private final Map<String, String> extensionMap = new HashMap<>();

    public ExtensionStrategy() {
        registerAll(CAT_IMAGES, "jpg", "jpeg", "png", "gif", "bmp", "webp");
        registerAll(CAT_DOCUMENTS, "pdf", "doc", "docx", "txt", "md", "ppt", "pptx", "xls", "xlsx");
        registerAll(CAT_CODE, "java", "py", "js", "ts", "html", "css", "c", "cpp");
    }

    /**
     * 批次註冊同一分類下的所有副檔名
     */
    private void registerAll(String category, String... extensions) {
        for (String ext : extensions) {
            extensionMap.put(ext, category);
        }
    }

    @Override
    public String resolveCategory(FileSystemNode node) {
        String name = node.getName();
        // 使用 lastIndexOf 確保多段副檔名（如 archive.tar.gz）只取最後一段
        int dotIndex = name.lastIndexOf('.');

        // 邊界檢查：
        // 1. dotIndex == -1：無副檔名（如 README）
        // 2. dotIndex == 0 ：隱藏檔（如 .gitignore）
        // 3. dotIndex == 結尾：點在最後且後方無字元（如 file.）
        if (dotIndex <= 0 || dotIndex == name.length() - 1) {
            return CAT_OTHERS;
        }

        // 擷取點後方的副檔名並轉為小寫，確保大小寫一致（如 .JPG -> jpg）
        // Locale.ROOT 避免受系統語系影響
        String ext = name.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
        return extensionMap.getOrDefault(ext, CAT_OTHERS);
    }
}