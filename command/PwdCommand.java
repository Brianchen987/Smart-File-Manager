package command;

import cli.ShellContext;

public class PwdCommand implements Command{
    @Override 
    public void execute(ShellContext context) throws Exception{
        System.out.println(context.getCurrentDirectory());
    }
}
