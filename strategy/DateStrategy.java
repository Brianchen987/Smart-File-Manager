package strategy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import model.FileSystemNode;

/**
 * 依檔案最後修改時間（年-月）進行分類的策略實作（Strategy Pattern）。
 */
public class DateStrategy implements OrganizationStrategy {

    private static final String CAT_UNKNOWN = "Unknown";

    // 日期格式只建立一次，例如 2026-12
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    @Override
    public String resolveCategory(FileSystemNode node) {
        try {
            // 用 Files.getLastModifiedTime(node.getPath()) 取得 FileTime
            FileTime fileTime = Files.getLastModifiedTime(node.getPath());
            // 把 FileTime 轉成 Instant
            Instant instant = fileTime.toInstant();
            // 轉成 ZonedDateTime
            ZonedDateTime dateTime = instant.atZone(ZoneId.systemDefault());
            // FORMAT.format(...) 回傳字串
            return FORMAT.format(dateTime);
        } catch (IOException e) {   // 步驟 1 會丟 IOException，用 try/catch 包住，失敗就 return CAT_UNKNOWN
            return CAT_UNKNOWN;
        }
    }
}