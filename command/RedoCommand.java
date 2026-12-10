package command;

import cli.CommandInvoker;
import cli.ShellContext;

public class RedoCommand implements Command {
    private final CommandInvoker invoker;

    public RedoCommand(CommandInvoker invoker) {
        this.invoker = invoker;
    }

    @Override
    public void execute(ShellContext context) throws Exception {
        // 呼叫 invoker 的 redo
        invoker.redo(context);
    }
}