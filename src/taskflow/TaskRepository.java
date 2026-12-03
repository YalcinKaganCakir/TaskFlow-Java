package taskflow;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

/** Stores data in a small human-portable TSV file (titles are base64-encoded). */
public final class TaskRepository {
    private final Path path;
    public TaskRepository(Path path) { this.path = Objects.requireNonNull(path); }

    public List<Task> load() throws IOException {
        if (!Files.exists(path)) return new ArrayList<>();
        List<Task> tasks = new ArrayList<>();
        int row = 0;
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            row++;
            if (line.isBlank()) continue;
            String[] parts = line.split("\\t", -1);
            if (parts.length != 5) throw new IOException("Invalid data file at row " + row);
            try {
                tasks.add(new Task(Integer.parseInt(parts[0]),
                    new String(Base64.getDecoder().decode(parts[1]), StandardCharsets.UTF_8),
                    Priority.parse(parts[2]), Boolean.parseBoolean(parts[3]), Instant.parse(parts[4])));
                if (!parts[3].equals("true") && !parts[3].equals("false")) throw new IllegalArgumentException();
            } catch (RuntimeException e) { throw new IOException("Invalid data file at row " + row, e); }
        }
        Set<Integer> ids = new HashSet<>();
        for (Task task : tasks) if (!ids.add(task.id())) throw new IOException("Duplicate ID in data file");
        return tasks;
    }

    public void save(List<Task> tasks) throws IOException {
        Path absolute = path.toAbsolutePath();
        Path parent = absolute.getParent();
        Files.createDirectories(parent);
        Path tmp = Files.createTempFile(parent, "taskflow-", ".tmp");
        try {
            List<String> rows = new ArrayList<>();
            for (Task t : tasks) rows.add(t.id() + "\t"
                + Base64.getEncoder().encodeToString(t.title().getBytes(StandardCharsets.UTF_8))
                + "\t" + t.priority() + "\t" + t.completed() + "\t" + t.createdAt());
            Files.write(tmp, rows, StandardCharsets.UTF_8);
            try { Files.move(tmp, absolute, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ignored) { Files.move(tmp, absolute, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); }
    }
}
