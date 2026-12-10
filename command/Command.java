package command;

import cli.ShellContext;

public interface Command {
    void execute(ShellContext context) throws Exception;
    default void undo(ShellContext context) throws Exception {} // 唯讀指令無需實作
    default boolean isUndoable() { return false; }             // 標記是否進入 undoStack
}
