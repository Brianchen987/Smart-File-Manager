package command;

import java.nio.file.Files;
import java.nio.file.Path;

import cli.ShellContext;

public class ChangeDirCommand implements Command {
    private final String target;

    public ChangeDirCommand(String target) {
        this.target = target;
    }

    @Override
    public void execute(ShellContext context) throws Exception {
        // 1. 用目前路徑 resolve(target)，再 normalize()
        Path newPath = context.getCurrentDirectory().resolve(target).normalize();
        // 2. 如果不是資料夾，丟出例外並附上清楚的訊息
        if(!Files.exists(newPath)){
            throw new IllegalArgumentException("Specified path does not exist.");
        }
        if(!Files.isDirectory(newPath)){
            throw new IllegalArgumentException("Specified path is not a directory.");
        }
        // 3. 更新 context
        context.setCurrentDirectory(newPath);
    }
}