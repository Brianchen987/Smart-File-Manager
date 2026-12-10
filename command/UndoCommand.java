package command;

import cli.CommandInvoker;
import cli.ShellContext;

public class UndoCommand implements Command {
    private final CommandInvoker invoker;

    public UndoCommand(CommandInvoker invoker) {
        this.invoker = invoker;
    }

    @Override
    public void execute(ShellContext context) throws Exception {
        // 呼叫 invoker 的 undo
        invoker.undo(context);
    }
}