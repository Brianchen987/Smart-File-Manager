package command;

import cli.ShellContext;

public class HelpCommand implements Command {
    @Override
    public void execute(ShellContext context) throws Exception {
        System.out.println("=== Smart File Manager - Available Commands ===");
        
        System.out.println("\n[Navigation & Viewing]");
        System.out.printf("  %-18s - %s%n", "ls", "List files and directories in the current path");
        System.out.printf("  %-18s - %s%n", "tree [depth]", "Show the directory tree (default depth: 2)");
        System.out.printf("  %-18s - %s%n", "pwd", "Print the current working directory");
        System.out.printf("  %-18s - %s%n", "cd <dir>", "Change current directory (supports '..')");

        System.out.println("\n[File & Directory Operations]");
        System.out.printf("  %-18s - %s%n", "mkdir <name>", "Create a new directory");
        System.out.printf("  %-18s - %s%n", "touch <name>", "Create a new empty file");
        System.out.printf("  %-18s - %s%n", "cp <src> <dest>", "Copy a file (directories not supported)");
        System.out.printf("  %-18s - %s%n", "mv <src> <dest>", "Move or rename a file or directory");
        System.out.printf("  %-18s - %s%n", "rm <name>", "Move a file or directory to trash folder (undoable)");
        System.out.printf("  %-18s - %s%n", "organize", "Sort files into folders by extension (undoable)");

        System.out.println("\n[History & Undo]");
        System.out.printf("  %-18s - %s%n", "undo", "Undo the last undoable operation");
        System.out.printf("  %-18s - %s%n", "redo", "Redo the previously undone operation");

        System.out.println("\n[System]");
        System.out.printf("  %-18s - %s%n", "help", "Show this help message");
        System.out.printf("  %-18s - %s%n", "exit", "Quit the shell");
        System.out.println();
    }
}