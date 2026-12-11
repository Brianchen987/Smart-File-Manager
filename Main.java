import cli.*;
import command.Command;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ShellContext context = new ShellContext();
        CommandInvoker invoker = new CommandInvoker();
        CommandParser parser = new CommandParser(invoker);
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Smart File Manager ===");
        System.out.println("Type 'help' to list commands, or 'exit' to quit.\n");

        while (true) {
            System.out.print(context.getCurrentDirectory() + " > ");
            if (!scanner.hasNextLine()) {
                System.out.println();   // 換行，避免下一行接在提示符號後面
                break;
            }
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            // Exit condition
            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Goodbye!");
                break;
            }

            // Parse and execute command
            try {
                Command cmd = parser.parse(input);
                invoker.executeCommand(cmd, context);
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        scanner.close();
    }
}