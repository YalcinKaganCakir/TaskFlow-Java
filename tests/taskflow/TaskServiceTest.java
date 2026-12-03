package taskflow;

import java.nio.file.*;
import java.time.*;

/** Self-contained tests; no external testing libraries needed. */
public final class TaskServiceTest {
    private static int assertions = 0;
    private static void check(boolean result, String msg) {
        assertions++;
        if (!result) throw new AssertionError(msg);
    }
    public static void main(String[] args) throws Exception {
        Path temp = Files.createTempDirectory("taskflow-test");
        try {
            Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
            TaskService service = new TaskService(new TaskRepository(temp.resolve("tasks.tsv")), clock);
            check(service.list("all").isEmpty(), "Initial task list should be empty");
            Task low = service.add("Read a book", Priority.LOW);
            Task high = service.add("Learn Java\tand SQL", Priority.HIGH);
            check(low.id() == 1 && high.id() == 2, "IDs increment");
            check(service.list("open").get(0).id() == 2, "Higher priority is first");
            check(service.list("all").size() == 2, "Tasks persisted");
            check(service.list("all").get(0).title().equals("Learn Java\tand SQL"), "Unicode-safe reversible encoding");
            service.complete(2);
            check(service.list("done").size() == 1, "Done filter");
            check(service.list("open").size() == 1, "Open filter");
            check(service.stats().contains("Completed: 1"), "Stats count");
            service.delete(1);
            check(service.list("all").size() == 1, "Deletion persisted");
            try { service.complete(1); throw new AssertionError("Missing ID should fail"); }
            catch (IllegalArgumentException expected) { assertions++; }
            try { service.add("  ", Priority.MEDIUM); throw new AssertionError("Empty title should fail"); }
            catch (IllegalArgumentException expected) { assertions++; }
            try { Priority.parse("urgent"); throw new AssertionError("Invalid priority should fail"); }
            catch (IllegalArgumentException expected) { assertions++; }
            System.out.println("PASS: " + assertions + " assertions");
        } finally {
            try (var files = Files.walk(temp)) { files.sorted(java.util.Comparator.reverseOrder()).forEach(path -> { try { Files.deleteIfExists(path); } catch (Exception ignored) {} }); }
        }
    }
}
