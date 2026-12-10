# Smart File Manager — 專案結構與設計說明

以 Java 撰寫的終端機檔案管理員，用來實踐物件導向設計：抽象類別與繼承、Composite Pattern、Command Pattern（含 Undo / Redo）、多型，並以 `java.nio.file` 操作真實檔案系統。

## 1. 目前進度

| 階段 | 內容 | 狀態 |
| --- | --- | --- |
| Iteration 1 | 三層式架構、`ls` `pwd` `cd` `mkdir` `touch` `rm` `help` | 完成 |
| Iteration 2 | `CommandInvoker`、`undo` / `redo`、`cp` `mv`、垃圾桶式 `rm` | 完成 |
| Iteration 3（部分） | `tree [depth]` | 完成 |
| Iteration 3（待做） | `OrganizationStrategy`、`organize`、`dedup`、`stats` | 規劃中 |

---

## 2. 專案目錄結構

```text
SmartFM/
├── Main.java                     # 程式進入點與 REPL 主迴圈
├── model/                        # 【模型層】檔案系統樹狀結構
│   ├── FileSystemNode.java       # 抽象基底類別
│   ├── RegularFile.java          # 檔案（葉節點）
│   └── DirectoryNode.java        # 資料夾（容器節點）
├── command/                      # 【指令層】每個指令一個類別
│   ├── Command.java              # 指令統一介面（含 undo / isUndoable）
│   ├── HelpCommand.java          # help
│   ├── ListCommand.java          # ls
│   ├── PwdCommand.java           # pwd
│   ├── ChangeDirCommand.java     # cd
│   ├── TreeCommand.java          # tree
│   ├── MakeDirCommand.java       # mkdir（可 undo）
│   ├── TouchCommand.java         # touch（可 undo）
│   ├── CopyCommand.java          # cp（可 undo）
│   ├── MoveCommand.java          # mv（可 undo）
│   ├── DeleteCommand.java        # rm，移入垃圾桶（可 undo）
│   ├── UndoCommand.java          # undo
│   └── RedoCommand.java          # redo
├── cli/                          # 【互動層】狀態、解析、調度
│   ├── ShellContext.java         # 目前目錄、根目錄、垃圾桶位置
│   ├── CommandParser.java        # 輸入字串 → Command（HashMap 註冊表）
│   └── CommandInvoker.java       # undoStack / redoStack 與指令調度
├── smart_file_manager_iterations_2_3_specification.md   # 後續迭代規格書
└── README.md
```

依賴方向：`cli` → `command` → `model`，下層不會引用上層（`command` 只透過參數使用 `cli.ShellContext`）。

---

## 3. 編譯與執行

在 `SmartFM/` 目錄下：

```bash
javac -encoding UTF-8 -d out Main.java model/*.java command/*.java cli/*.java
java -cp out Main
```

提示：

- 垃圾桶會建在**啟動程式時所在的資料夾**，測試 `rm` 時請從獨立的沙盒資料夾啟動，避免影響原始碼：

  ```bash
  mkdir D:\Workspace\sandbox
  cd D:\Workspace\sandbox
  java -cp "D:\Workspace\Iteration2\SmartFM\out" Main
  ```

- 如果 `tree` 的 `├──`、`│` 顯示成亂碼，改用：

  ```bash
  java -Dstdout.encoding=UTF-8 -cp out Main
  ```

- 每次修改程式碼後都要重新編譯。

---

## 4. 支援指令

| 指令 | 對應類別 | 說明 | 可 undo |
| --- | --- | --- | :---: |
| `ls` | `ListCommand` | 列出目前目錄的類型、大小、名稱（隱藏垃圾桶） | |
| `pwd` | `PwdCommand` | 印出目前路徑 | |
| `cd <dir>` | `ChangeDirCommand` | 切換目錄 | |
| `tree [depth]` | `TreeCommand` | 以樹狀圖顯示目前目錄，預設深度 2，資料夾排前面並加 `/` | |
| `mkdir <name>` | `MakeDirCommand` | 建立資料夾，父資料夾必須存在 | ✔ |
| `touch <name>` | `TouchCommand` | 建立空白檔案，父資料夾必須存在 | ✔ |
| `cp <src> <dest>` | `CopyCommand` | 複製檔案；`dest` 是資料夾時沿用原檔名；不覆蓋、不支援資料夾 | ✔ |
| `mv <src> <dest>` | `MoveCommand` | 移動或重新命名；`dest` 是資料夾時放進去；不覆蓋 | ✔ |
| `rm <name>` | `DeleteCommand` | 移入垃圾桶（可處理非空資料夾） | ✔ |
| `undo` | `UndoCommand` | 復原最近一個可復原的指令 | |
| `redo` | `RedoCommand` | 重做最近一次被復原的指令 | |
| `help` | `HelpCommand` | 顯示可用指令 | |
| `exit` | *(Main 內建)* | 結束程式 | |

指令名稱不分大小寫。有參數的指令要求參數數量**剛好正確**，否則顯示 `Usage: ...`，因此目前不支援名稱含空格的路徑。

---

## 5. 各層職責與核心類別

### A. 進入點：`Main`

- 建立 `ShellContext`、`CommandInvoker`、`CommandParser`，啟動 REPL 讀取迴圈。
- 空行直接略過，`exit` 結束程式。
- 解析與執行都包在迴圈內的 `try-catch`，印出 `Error: <訊息>` 後繼續下一輪，程式不會因輸入錯誤而崩潰。

### B. 模型層：`model`

| 類別 | 類型 | 說明 |
| --- | --- | --- |
| `FileSystemNode` | `abstract class` | 共用屬性 `path`、`name`；抽象方法 `getSize()`、`isDirectory()` |
| `RegularFile` | `class` | 葉節點；`getSize()` 回傳檔案大小，讀取失敗回傳 `0` |
| `DirectoryNode` | `class` | 容器節點；`loadChildren()` 遞迴載入子節點，`getChildren()` 回傳唯讀清單，`getSize()` 遞迴加總 |

**Composite Pattern**：呼叫端不必區分檔案或資料夾，統一透過 `FileSystemNode` 計算大小、判斷類型。

### C. 互動層：`cli`

| 類別 | 說明 |
| --- | --- |
| `ShellContext` | 保存 `currentDirectory`（可變）與 `rootDirectory`（啟動時的資料夾，不可變），並提供 `getTrashDirectory()`，回傳 `rootDirectory/.smartfm_trash` |
| `CommandParser` | 內部以 `Map<String, Function<String[], Command>>` 註冊每個指令的建立方式；`requireArgs` 統一檢查參數數量，`parseDepth` 處理 `tree` 的可選參數。新增指令只要多一行 `registry.put(...)` |
| `CommandInvoker` | 維護 `undoStack` 與 `redoStack`，提供 `executeCommand`、`undo`、`redo` |

### D. 指令層：`command`

```java
public interface Command {
    void execute(ShellContext context) throws Exception;
    default void undo(ShellContext context) throws Exception {}   // 唯讀指令不需實作
    default boolean isUndoable() { return false; }                // 是否進入 undoStack
}
```

每個指令是獨立類別（單一職責），`Main` 與 `CommandInvoker` 只認 `Command` 介面，實際執行哪個指令由多型決定。

---

## 6. 執行資料流

輸入 `rm a.txt`：

1. `Main` 讀取字串，呼叫 `parser.parse("rm a.txt")`。
2. `CommandParser` 切分字串，從註冊表取出 `rm` 的建立函式，回傳 `new DeleteCommand("a.txt")`。
3. `Main` 呼叫 `invoker.executeCommand(cmd, context)`。
4. `DeleteCommand.execute` 把檔案移入垃圾桶，並記錄原路徑與垃圾桶路徑。
5. 執行成功且 `isUndoable()` 為 `true`，`CommandInvoker` 把指令推入 `undoStack`，並清空 `redoStack`。

之後輸入 `undo`：`UndoCommand` 呼叫 `invoker.undo(context)`，由 invoker 取出 `undoStack` 頂端的指令，呼叫它的 `undo()`，成功後移到 `redoStack`。

---

## 7. Undo / Redo 設計規則

| 規則 | 原因 |
| --- | --- |
| `execute` 成功後才推入 `undoStack` | 失敗的指令不該進入歷史 |
| 執行新的可 undo 指令時清空 `redoStack` | 新操作之後，舊的重做歷史不再有意義 |
| `redo` 不經過 `executeCommand` | 否則 `redoStack` 會被自己清空 |
| `undo()` 先 `peek`，成功後才 `pop` | `undo()` 失敗時指令仍留在堆疊，排除問題後可重試 |
| 指令第一次成功後，保存**解析好的絕對路徑**（`createdPath`、`from` / `to`、`trashPath`） | `cd` 到別處後再 `undo` / `redo`，仍然作用在原本的位置 |
| 檢查「目前位置是否在目標之內」（`Path.startsWith`） | 避免刪除或搬走 shell 正站著的資料夾 |
| `execute` 的輸入錯誤丟 `IllegalArgumentException`，`undo` 的狀態問題丟 `IllegalStateException` | 錯誤來源分類清楚，訊息統一由 `Main` 印出 |
| `Undo: ` / `Redo: ` 前綴由 `CommandInvoker` 統一印出 | 指令本身只負責動作的訊息 |

### 垃圾桶機制（`rm`）

- 位置：`<啟動資料夾>/.smartfm_trash/<timestamp>_<原檔名>`。
- `rm` 以 `Files.move` 移入垃圾桶，`undo` 搬回原處；`redo` 再次搬進垃圾桶。
- 拒絕刪除：不存在的目標、目前位置所在的資料夾（或其上層）、垃圾桶本身（或包含垃圾桶的資料夾）。
- `ls` 與 `tree` 會隱藏垃圾桶。

---

## 8. 錯誤處理慣例

- 所有指令在 `execute` / `undo` 內以 `throws Exception` 向外拋出，由 `Main` 統一捕捉。
- 檔案系統例外（例如 `DirectoryNotEmptyException`）在指令內轉換成使用者看得懂的訊息，而不是直接顯示路徑。
- `parse` 階段的錯誤：空輸入、未知指令、參數數量錯誤（顯示 `Usage: ...`）。

---

## 9. 已知限制

- 路徑名稱含空格無法使用（參數以空白切分，且參數數量必須剛好正確）。
- `loadChildren()` 一次遞迴載入整棵樹，大型資料夾較慢；符號連結若形成迴圈可能造成無限遞迴。
- 讀取失敗的資料夾，大小統計會偏小。
- 垃圾桶不會自動清空。
- 跨磁碟時，非空資料夾無法 `mv` 或移入垃圾桶。
- `cp` 的 `undo` 會直接刪除複製出的檔案，不檢查它在複製後是否被修改。
- `undo` 失敗（例如垃圾桶內容被外部刪除）時，該指令會留在堆疊頂端，需要重新啟動程式才能繼續復原更早的操作。
- 不帶參數的指令（`ls`、`pwd` 等）會忽略多餘的參數。

---

## 10. 後續規劃（Iteration 3）

```text
SmartFM/
├── strategy/                        # 可抽換的演算法（Strategy Pattern）
│   ├── OrganizationStrategy.java    # resolveCategory(FileSystemNode)
│   ├── ExtensionStrategy.java       # 依副檔名分類
│   └── DateStrategy.java            # 依修改年月分類
├── service/
│   └── DuplicateFinderService.java  # 依大小分組 + SHA-256 找重複檔
└── command/
    ├── OrganizeCommand.java         # organize [--by-ext | --by-date]（可 undo）
    ├── DedupCommand.java            # dedup
    └── StatsCommand.java            # stats
```

編譯指令屆時需加入 `strategy/*.java service/*.java`。`stats`、`dedup` 遞迴掃描時要排除 `.smartfm_trash`。
