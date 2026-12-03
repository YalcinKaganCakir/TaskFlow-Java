package taskflow;

import java.nio.file.Path;
import java.time.Clock;
import java.util.Arrays;

public final class Main {
    private Main() { }
    public static void main(String[] args) {
        String data = System.getenv().getOrDefault("TASKFLOW_DATA", "tasks.tsv");
        TaskService service = new TaskService(new TaskRepository(Path.of(data)), Clock.systemUTC());
        try {
            if (args.length == 0 || args[0].equalsIgnoreCase("help")) { help(); return; }
            switch (args[0].toLowerCase(java.util.Locale.ROOT)) {
                case "add" -> {
                    if (args.length < 3) throw new IllegalArgumentException("Usage: add LOW|MEDIUM|HIGH task title");
                    Task added = service.add(String.join(" ", Arrays.copyOfRange(args, 2, args.length)), Priority.parse(args[1]));
                    System.out.println("Created task #" + added.id());
                }
                case "list" -> {
                    if (args.length > 2) throw new IllegalArgumentException("Usage: list [all|open|done]");
                    for (Task t : service.list(args.length == 2 ? args[1] : "all"))
                        System.out.printf("#%-3d [%s] %-6s %s%n", t.id(), t.completed() ? "x" : " ", t.priority(), t.title());
                }
                case "done" -> { exactLength(args, 2); service.complete(Integer.parseInt(args[1])); System.out.println("Task completed"); }
                case "delete" -> { exactLength(args, 2); service.delete(Integer.parseInt(args[1])); System.out.println("Task deleted"); }
                case "stats" -> { exactLength(args, 1); System.out.println(service.stats()); }
                default -> throw new IllegalArgumentException("Unknown command: " + args[0]);
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void exactLength(String[] args, int len) {
        if (args.length != len) throw new IllegalArgumentException("Invalid arguments. Run 'help' for usage.");
    }
    private static void help() {
        System.out.println("TaskFlow — Java Task Manager\n"
            + "  add HIGH Finish database assignment\n"
            + "  list [all|open|done]\n"
            + "  done 1\n"
            + "  delete 1\n"
            + "  stats\n"
            + "  help\n\nSet TASKFLOW_DATA to choose a custom data file.");
    }
}
