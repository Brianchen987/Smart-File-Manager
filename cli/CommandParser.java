package cli;

import command.*;
import strategy.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class CommandParser {

    private final Map<String, Function<String[], Command>> registry = new HashMap<>();

    public CommandParser(CommandInvoker invoker) {
        registry.put("ls",    tokens -> new ListCommand());
        registry.put("pwd",   tokens -> new PwdCommand());
        registry.put("help",  tokens -> new HelpCommand());
        registry.put("cd",    tokens -> new ChangeDirCommand(requireArgs(tokens, 1, "Usage: cd <dir>")[0]));
        registry.put("mkdir", tokens -> new MakeDirCommand(requireArgs(tokens, 1, "Usage: mkdir <name>")[0]));
        registry.put("touch", tokens -> new TouchCommand(requireArgs(tokens, 1, "Usage: touch <name>")[0]));
        registry.put("rm",    tokens -> new DeleteCommand(requireArgs(tokens, 1, "Usage: rm <name>")[0]));
        registry.put("undo",  tokens -> new UndoCommand(invoker));
        registry.put("redo",  tokens -> new RedoCommand(invoker));
        registry.put("mv",    tokens -> {
            String[] args = requireArgs(tokens, 2, "Usage: mv <source> <destination>");
            return new MoveCommand(args[0], args[1]);
        });
        registry.put("cp",    tokens -> {
            String[] args = requireArgs(tokens, 2, "Usage: cp <source> <destination>");
            return new CopyCommand(args[0], args[1]);
        });
        registry.put("tree",  tokens -> new TreeCommand(parseDepth(tokens)));
        registry.put("organize", tokens -> {
            // 沒有參數 -> 依副檔名；--by-date -> 依修改日期；其他 -> 丟 usage
            String usage = "Usage: organize [--by-date]";
            if (tokens.length == 1) {
                return new OrganizeCommand(new ExtensionStrategy());
            }
            if (tokens.length == 2 && tokens[1].equals("--by-date")) {
                return new OrganizeCommand(new DateStrategy());
            }
            throw new IllegalArgumentException(usage);
        });
    }

    public Command parse(String input) {
        // 1. 空輸入檢查
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Command cannot be empty.");
        }
        // 2. trim + split，取出 commandName（小寫）
        String[] tokens = input.trim().split("\\s+");
        String commandName = tokens[0].toLowerCase();

        // 3. 用 commandName 從 registry 取出 Function
        Function<String[], Command> factory = registry.get(commandName);
        // 4. 取不到（null）-> 丟 Unknown command 例外
        if (factory == null) {
            throw new IllegalArgumentException("Unknown command: " + commandName);
        }
        // 5. 取得到 -> 呼叫它的 apply(tokens)，回傳結果
        return factory.apply(tokens);
    }

    private String[] requireArgs(String[] tokens, int count, String usage) {
        // 1. 參數數量 = tokens.length - 1，不等於 count -> 丟 IllegalArgumentException(usage)
        if (tokens.length - 1 != count) {
            throw new IllegalArgumentException(usage);
        }
        // 2. 否則回傳 tokens 中第 1 個到第 count 個（提示：Arrays.copyOfRange）
        return Arrays.copyOfRange(tokens, 1, count + 1);
    }
    
    // for TreeCommand(int depth)
    private int parseDepth(String[] tokens) {
        String usage = "Usage: tree [depth]";
        // 1. tokens.length > 2 -> 丟 IllegalArgumentException(usage)
        if(tokens.length > 2){
            throw new IllegalArgumentException(usage);
        }
        // 2. tokens.length == 1 -> 回傳預設深度 2
        if(tokens.length == 1){
            return 2;
        }
        // 3. try { 把 tokens[1] 轉成 int }
        //    catch (NumberFormatException e) { 丟 IllegalArgumentException(usage) }
        int result;
        try{
            result = Integer.parseInt(tokens[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(usage); 
        }
        // 4. 轉出來的數字 < 1 -> 丟 IllegalArgumentException(usage)
        if(result < 1){
            throw new IllegalArgumentException(usage);
        }
        // 5. 回傳數字
        return result;
    }
}