package cli;

import command.Command;
import java.util.ArrayDeque;
import java.util.Deque;

public class CommandInvoker {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public void executeCommand(Command cmd, ShellContext ctx) throws Exception {
        // 1. 執行
        cmd.execute(ctx);
        // 2. 成功後：若 isUndoable，push 進 undoStack 並清空 redoStack
        if(cmd.isUndoable()){
            undoStack.push(cmd);
            redoStack.clear();
        }
    }

    public void undo(ShellContext ctx) throws Exception {
        // 空 -> 丟例外
        if(undoStack.isEmpty()){
            throw new IllegalStateException("Nothing to undo.");
        }
        // pop -> 呼叫 undo -> push 進 redoStack
        Command cmd = undoStack.peek();
        System.out.print("Undo: ");
        cmd.undo(ctx);
        undoStack.pop();
        redoStack.push(cmd);
    }

    public void redo(ShellContext ctx) throws Exception {
        // 空 -> 丟例外
        if(redoStack.isEmpty()){
            throw new IllegalStateException("Nothing to redo.");
        }
        // pop -> 呼叫 execute -> push 回 undoStack
        Command cmd = redoStack.peek();
        System.out.print("Redo: ");
        cmd.execute(ctx);
        redoStack.pop();
        undoStack.push(cmd);
    }
}