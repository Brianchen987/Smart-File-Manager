# Smart File Manager — 專案結構與設計說明

以 Java 撰寫的終端機檔案管理員，用來實踐物件導向設計：抽象類別與繼承、Composite Pattern、Command Pattern（含 Undo / Redo）、Strategy Pattern、多型，並以 `java.nio.file` 操作真實檔案系統。

「Smart」的部分是 `organize`：一個指令依檔案類型（預設）或修改月份（`--by-date`）自動整理資料夾，並且可以完整復原。

## 1. 目前進度

| 階段 | 內容 | 狀態 | Git tag |
| --- | --- | --- | --- |
| Iteration 1 | 三層式架構、`ls` `pwd` `cd` `mkdir` `touch` `rm` `help` | 完成 | |
| Iteration 2 | `CommandInvoker`、`undo` / `redo`、`cp` `mv`、垃圾桶式 `rm` | 完成 | `iteration-2` |
| Iteration 3（已完成） | `tree [depth]`、`organize`（`OrganizationStrategy` + `ExtensionStrategy`） | 完成 | `iteration-3-organize` |
| Iteration 3（已完成） | `DateStrategy` 與 `organize --by-date` | 完成 | `iteration-3-date` |
| Iteration 3（規劃中） | `dedup`、`stats` | 規劃中 | |

---

## 2. 專案目錄結構

```text
SmartFM/
├── Main.java                         # 程式進入點與 REPL 主迴圈
├── model/                            # 【模型層】檔案系統樹狀結構
│   ├── FileSystemNode.java           # 抽象基底類別
│   ├── RegularFile.java              # 檔案（葉節點）
│   └── DirectoryNode.java            # 資料夾（容器節點）
├── strategy/                         # 【策略層】可抽換的分類演算法
│   ├── OrganizationStrategy.java     # 介面：resolveCategory(FileSystemNode)
│   ├── ExtensionStrategy.java        # 依副檔名分類（預設）
│   └── DateStrategy.java             # 依最後修改年月分類（--by-date）
├── command/                          # 【指令層】每個指令一個類別
│   ├── Command.java                  # 指令統一介面（含 undo / isUndoable）
│   ├── HelpCommand.java              # help
│   ├── ListCommand.java              # ls
│   ├── PwdCommand.java               # pwd
│   ├── ChangeDirCommand.java         # cd
│   ├── TreeCommand.java              # tree
│   ├── MakeDirCommand.java           # mkdir（可 undo）
│   ├── TouchCommand.java             # touch（可 undo）
│   ├── CopyCommand.java              # cp（可 undo）
│   ├── MoveCommand.java              # mv（可 undo）
│   ├── DeleteCommand.java            # rm，移入垃圾桶（可 undo）
│   ├── OrganizeCommand.java          # organize（可 undo）
│   ├── UndoCommand.java              # undo
│   └── RedoCommand.java              # redo
├── cli/                              # 【互動層】狀態、解析、調度
│   ├── ShellContext.java             # 目前目錄、根目錄、垃圾桶位置
│   ├── CommandParser.java            # 輸入字串 → Command（HashMap 註冊表）
│   └── CommandInvoker.java           # undoStack / redoStack 與指令調度
├── build.bat                         # Windows 一鍵編譯
├── demo.bat                          # Windows 一鍵建立示範沙盒並啟動
├── .gitignore                        # 排除 out/、*.class、.smartfm_trash/、.vscode/
└── README.md
```

依賴關係：

- `model` 不依賴任何其他層。
- `strategy` 只依賴 `model`。
- `command` 依賴 `model`、`strategy`，以及 `cli` 的 `ShellContext`（`UndoCommand` / `RedoCommand` 還會持有 `CommandInvoker`）。
- `cli` 依賴 `command`：`CommandParser` 負責建立各個 `Command`，`CommandInvoker` 只認 `Command` 介面。

因此 `cli` 與 `command` 之間是**雙向引用**（見「已知限制」）。

---

## 3. 編譯與執行

需要 Java 8 以上（已用 `--release 8` 驗證可編譯）。在 `SmartFM/` 目錄下：

```bash
javac -encoding UTF-8 -d out Main.java model/*.java command/*.java cli/*.java strategy/*.java
java -cp out Main
```

### Windows 快速方式

| 腳本 | 作用 |
| --- | --- |
| `build.bat` | 清掉舊的 `out/`，重新編譯全部原始碼 |
| `demo.bat` | 必要時先編譯，建立示範沙盒並從沙盒內啟動程式 |

> **注意**：
>
> - `demo.bat` 每次都會**刪除並重建**專案資料夾旁邊的 `..\sandbox`，請不要把重要檔案放在那裡。
> - `demo.bat` 只在 `out\command\OrganizeCommand.class` 不存在時才會先編譯。**修改程式碼之後，請先執行 `build.bat`**，否則示範會用到舊的編譯結果。

### 其他提示

- 垃圾桶會建在**啟動程式時所在的資料夾**。測試 `rm`、`organize` 時請從獨立的沙盒資料夾啟動，避免影響原始碼：

  ```bash
  mkdir D:\Workspace\sandbox
  cd D:\Workspace\sandbox
  java -Dstdout.encoding=UTF-8 -cp <專案路徑>\out Main
  ```

- 如果 `tree` 的 `├──`、`│` 顯示成亂碼，加上 `-Dstdout.encoding=UTF-8`（`demo.bat` 已經加上）。
- 每次修改程式碼後都要重新編譯。

---

## 4. 支援指令

| 指令 | 對應類別 | 說明 | 可 undo |
| --- | --- | --- | :---: |
| `ls` | `ListCommand` | 列出目前目錄的類型、大小、名稱（隱藏垃圾桶） | |
| `pwd` | `PwdCommand` | 印出目前路徑 | |
| `cd <dir>` | `ChangeDirCommand` | 切換目錄 | |
| `tree [depth]` | `TreeCommand` | 以樹狀圖顯示目前目錄，預設深度 2，資料夾排前面並加 `/`，隱藏垃圾桶 | |
| `mkdir <name>` | `MakeDirCommand` | 建立資料夾，父資料夾必須存在 | ✔ |
| `touch <name>` | `TouchCommand` | 建立空白檔案，父資料夾必須存在 | ✔ |
| `cp <src> <dest>` | `CopyCommand` | 複製檔案；`dest` 是資料夾時沿用原檔名；不覆蓋、不支援資料夾 | ✔ |
| `mv <src> <dest>` | `MoveCommand` | 移動或重新命名；`dest` 是資料夾時放進去；不覆蓋 | ✔ |
| `rm <name>` | `DeleteCommand` | 移入垃圾桶（可處理非空資料夾） | ✔ |
| `organize [--by-date]` | `OrganizeCommand` | 預設依副檔名把目前資料夾的檔案分到 `Images`、`Documents`、`Code`、`Others`；加上 `--by-date` 則依最後修改年月分到 `2026-12` 這樣的資料夾 | ✔ |
| `undo` | `UndoCommand` | 復原最近一個可復原的指令 | |
| `redo` | `RedoCommand` | 重做最近一次被復原的指令 | |
| `help` | `HelpCommand` | 顯示可用指令 | |
| `exit` | *(Main 內建)* | 結束程式（按 Ctrl+D / Ctrl+Z 結束輸入也會正常離開） | |

指令名稱不分大小寫。有參數的指令要求參數數量**剛好正確**，否則顯示 `Usage: ...`，因此目前不支援名稱含空格的路徑。`organize` 是例外：可以不帶參數，或只帶 `--by-date`，其他寫法都顯示 `Usage: organize [--by-date]`。

### `organize` 的分類規則（預設：依副檔名）

| 分類 | 副檔名（不分大小寫） |
| --- | --- |
| `Images` | jpg、jpeg、png、gif、bmp、webp |
| `Documents` | pdf、doc、docx、txt、md、ppt、pptx、xls、xlsx |
| `Code` | java、py、js、ts、html、css、c、cpp |
| `Others` | 其他所有檔案，包含沒有副檔名（`LICENSE`）、隱藏檔（`.gitignore`）、結尾是點（`file.`）；多段副檔名只看最後一段（`archive.tar.gz` → `gz` → `Others`） |

### `organize --by-date` 的分類規則

| 項目 | 說明 |
| --- | --- |
| 資料夾名稱 | 檔案**最後修改時間**的年月，格式 `yyyy-MM`，例如 `2026-12` |
| 時區 | 使用電腦目前的時區 |
| 讀不到時間 | 歸入 `Unknown` |
| 其他行為 | 與依副檔名相同：只處理第一層檔案、不覆蓋、可 `undo` / `redo` |

---

## 5. 各層職責與核心類別

### A. 進入點：`Main`

- 建立 `ShellContext`、`CommandInvoker`、`CommandParser`，啟動 REPL 讀取迴圈。
- 空行直接略過，`exit` 或輸入結束（EOF）時離開。
- 解析與執行都包在迴圈內的 `try-catch`，印出 `Error: <訊息>` 後繼續下一輪，程式不會因輸入錯誤而崩潰。

### B. 模型層：`model`

| 類別 | 類型 | 說明 |
| --- | --- | --- |
| `FileSystemNode` | `abstract class` | 共用屬性 `path`、`name`；抽象方法 `getSize()`、`isDirectory()` |
| `RegularFile` | `class` | 葉節點；`getSize()` 回傳檔案大小，讀取失敗回傳 `0` |
| `DirectoryNode` | `class` | 容器節點；`loadChildren()` 遞迴載入子節點，`getChildren()` 回傳唯讀清單，`getSize()` 遞迴加總 |

**Composite Pattern**：呼叫端不必區分檔案或資料夾，統一透過 `FileSystemNode` 計算大小、判斷類型。

### C. 策略層：`strategy`

| 類別 | 說明 |
| --- | --- |
| `OrganizationStrategy` | 介面，只有一個方法 `String resolveCategory(FileSystemNode node)`，回傳分類資料夾名稱 |
| `ExtensionStrategy` | 以 `Map<String, String>`（副檔名 → 分類）查表，查不到回傳 `Others` |
| `DateStrategy` | 以 `Files.getLastModifiedTime` 取得最後修改時間，格式化成 `yyyy-MM`；讀取失敗回傳 `Unknown` |

**Strategy Pattern**：`OrganizeCommand` 只依賴 `OrganizationStrategy` 介面。新增分類規則只需要新增一個實作類別，並在 `CommandParser` 選擇它，`OrganizeCommand` 本身不用修改（開放封閉原則）。`DateStrategy` 就是這樣加進來的，不需要修改 `OrganizeCommand`。

### D. 互動層：`cli`

| 類別 | 說明 |
| --- | --- |
| `ShellContext` | 保存 `currentDirectory`（可變）與 `rootDirectory`（啟動時的資料夾，不可變），並提供 `getTrashDirectory()`，回傳 `rootDirectory/.smartfm_trash` |
| `CommandParser` | 內部以 `Map<String, Function<String[], Command>>` 註冊每個指令的建立方式；`requireArgs` 統一檢查參數數量，`parseDepth` 處理 `tree` 的可選參數。新增指令只要多一行 `registry.put(...)` |
| `CommandInvoker` | 維護 `undoStack` 與 `redoStack`，提供 `executeCommand`、`undo`、`redo`，並統一印出 `Undo: ` / `Redo: ` 前綴 |

### E. 指令層：`command`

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

輸入 `organize`（`organize --by-date` 的差別只在步驟 2 傳入 `new DateStrategy()`）：

1. `Main` 讀取字串，呼叫 `parser.parse("organize")`。
2. `CommandParser` 從註冊表取出 `organize` 的建立函式，回傳 `new OrganizeCommand(new ExtensionStrategy())`。
3. `Main` 呼叫 `invoker.executeCommand(cmd, context)`。
4. `OrganizeCommand.execute` 掃描目前資料夾，向 strategy 詢問每個檔案的分類，建立分類資料夾並搬移檔案，同時記錄「原路徑 → 新路徑」。
5. 執行成功且 `isUndoable()` 為 `true`，`CommandInvoker` 把指令推入 `undoStack`，並清空 `redoStack`。

之後輸入 `undo`：`UndoCommand` 呼叫 `invoker.undo(context)`，由 invoker 取出 `undoStack` 頂端的指令，呼叫它的 `undo()`，成功後移到 `redoStack`。

---

## 7. Undo / Redo 設計規則

| 規則 | 原因 |
| --- | --- |
| `execute` 成功後才推入 `undoStack` | 失敗的指令不該進入歷史（例如 `organize` 沒有東西可整理時丟出例外，就不會產生空的 undo） |
| 執行新的可 undo 指令時清空 `redoStack` | 新操作之後，舊的重做歷史不再有意義 |
| `redo` 不經過 `executeCommand` | 否則 `redoStack` 會被自己清空 |
| `undo()` 先 `peek`，成功後才 `pop` | `undo()` 失敗時指令仍留在堆疊，排除問題後可重試 |
| 指令第一次成功後，保存**解析好的絕對路徑**（`createdPath`、`from` / `to`、`trashPath`、`moves`） | `cd` 到別處後再 `undo` / `redo`，仍然作用在原本的位置 |
| 檢查「目前位置是否在目標之內」（`Path.startsWith`） | 避免刪除或搬走 shell 正站著的資料夾 |
| `execute` 的輸入錯誤丟 `IllegalArgumentException`，`undo` 的狀態問題丟 `IllegalStateException` | 錯誤來源分類清楚，訊息統一由 `Main` 印出 |
| `Undo: ` / `Redo: ` 前綴由 `CommandInvoker` 統一印出 | 指令本身只負責動作的訊息 |

### 垃圾桶機制（`rm`）

- 位置：`<啟動資料夾>/.smartfm_trash/<timestamp>_<原檔名>`。
- `rm` 以 `Files.move` 移入垃圾桶，`undo` 搬回原處；`redo` 再次搬進垃圾桶。
- 拒絕刪除：不存在的目標、目前位置所在的資料夾（或其上層）、垃圾桶本身（或包含垃圾桶的資料夾）。
- `ls` 與 `tree` 會隱藏垃圾桶。

### `organize` 的設計

| 項目 | 說明 |
| --- | --- |
| 範圍 | 只處理目前資料夾**直接底下的一般檔案**，不遞迴，資料夾（含垃圾桶）一律跳過 |
| 兩階段 | `buildPlan` 只讀取、產生「原路徑 → 新路徑」計畫；`applyPlan` 才真正建立資料夾與搬移 |
| 不覆蓋 | 目標已存在、或分類名稱被檔案佔用時，跳過該檔案並顯示 `Skipped` |
| 只記成功的 | `moves` 只保存**實際搬移成功**的檔案，`undo` 才不會誤判被跳過的檔案 |
| `redo` | 重用同一份 `moves`，不重新掃描，並重新建立被 `undo` 刪掉的分類資料夾 |
| `undo` 前檢查 | 全部檢查通過才動手：目標都還在、原位置沒被佔用、目前位置不在本次新建的分類資料夾內 |
| 分類資料夾 | 只刪除**這次新建**的資料夾（事先就存在的 `Images` 會保留）；資料夾內若已有別的檔案則保留並提示 |
| 沒有東西可整理 | 丟出 `Nothing to organize.`，因此不會進入 undo 堆疊 |
| 選擇 strategy | 由 `CommandParser` 決定：不帶參數用 `ExtensionStrategy`，`--by-date` 用 `DateStrategy`；`OrganizeCommand` 只拿到介面 |

---

## 8. 示範流程（`demo.bat`）

`demo.bat` 會建立下列沙盒並從裡面啟動：

```text
sandbox/
├── archive/
│   ├── meeting_notes.txt
│   └── budget.xlsx
├── report.pdf
├── Demo.java
├── diagram.png
└── LICENSE
```

建議的展示順序：

| 步驟 | 指令 | 展示重點 |
| --- | --- | --- |
| 1 | `ls`、`tree` | Composite Pattern：資料夾大小是遞迴加總 |
| 2 | `organize` | Strategy Pattern：`Organized 4 file(s) into 4 folder(s).` |
| 3 | `tree` | 看到 `Documents/`、`Code/`、`Images/`、`Others/` |
| 4 | `undo` | Command Pattern：一次還原所有搬移，分類資料夾也消失 |
| 5 | `redo` | 重做，不重新掃描 |
| 6 | `rm Documents/report.pdf`、`undo` | 垃圾桶機制：刪除可以還原（整理後 `report.pdf` 已經在 `Documents/` 裡） |
| 7 | `cd archive`、`undo` | 路徑沿用：人在別的資料夾，仍然正確還原 `organize`，`ls` 看得到檔案回到沙盒根目錄 |
| 8 | `redo`、`help` | 重做整理；指令清單 |
| 9 | `undo`、`organize --by-date`、`tree` | 換一個 strategy，指令不變：檔案改依修改年月分類。示範檔案都是剛建立的，通常會全部落在同一個資料夾（例如 `2026-12`） |

---

## 9. 錯誤處理慣例

- 所有指令在 `execute` / `undo` 內以 `throws Exception` 向外拋出，由 `Main` 統一捕捉。
- 檔案系統例外（例如 `DirectoryNotEmptyException`）在指令內轉換成使用者看得懂的訊息，而不是直接顯示路徑。
- `parse` 階段的錯誤：空輸入、未知指令、參數數量錯誤（顯示 `Usage: ...`）。

---

## 10. 已知限制

- 路徑名稱含空格無法使用（參數以空白切分，且參數數量必須剛好正確）。
- `loadChildren()` 一次遞迴載入整棵樹，大型資料夾較慢；符號連結若形成迴圈可能造成無限遞迴。
- 讀取失敗的資料夾，大小統計會偏小。
- 垃圾桶不會自動清空。
- 跨磁碟時，非空資料夾無法 `mv` 或移入垃圾桶。
- `cp` 的 `undo` 會直接刪除複製出的檔案，不檢查它在複製後是否被修改。
- `organize` 只整理目前資料夾的第一層；隱藏檔（如 `.gitignore`）會被歸到 `Others`。
- `organize` 的 `undo` 如果在搬移中途因系統錯誤（權限、檔案被占用）失敗，可能只還原一部分。
- `undo` 失敗（例如垃圾桶內容被外部刪除）時，該指令會留在堆疊頂端，需要重新啟動程式才能繼續復原更早的操作。
- 不帶參數的指令（`ls`、`pwd`、`help`、`undo`、`redo`）會忽略多餘的參數；`organize` 與 `tree` 則會檢查參數。
- `organize --by-date` 使用**最後修改時間**（不是建立時間），並依電腦目前的時區換算；檔案日期若在分類前被改過，分類結果會跟著改變。
- 要測試不同月份，需要先把檔案的修改時間改舊（Linux / Git Bash：`touch -d "2026-10-05" a.txt`）；專案內建的 `touch` 只會建立新的空檔案，不能設定日期；在 Windows 上可以改用 PowerShell：`(Get-Item a.txt).LastWriteTime = '2026-10-05'`。
- `cli` 與 `command` 之間有雙向引用（`UndoCommand` / `RedoCommand` 持有 `CommandInvoker`）；若要完全單向，可以改成讓 `Command` 透過 `ShellContext` 取得 invoker，或由 `Main` 處理 `undo` / `redo`。

---

## 11. 後續規劃（Iteration 3 其餘項目）

```text
SmartFM/
├── service/
│   └── DuplicateFinderService.java  # 依大小分組 + SHA-256 找重複檔
└── command/
    ├── DedupCommand.java            # dedup
    └── StatsCommand.java            # stats
```

- `stats`、`dedup` 遞迴掃描時要排除 `.smartfm_trash`。
- 編譯指令屆時需加入 `service/*.java`。
