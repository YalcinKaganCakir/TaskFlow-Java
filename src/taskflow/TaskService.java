package taskflow;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

public final class TaskService {
    private final TaskRepository repository;
    private final Clock clock;
    public TaskService(TaskRepository repository, Clock clock) {
        this.repository = Objects.requireNonNull(repository);
        this.clock = Objects.requireNonNull(clock);
    }

    public Task add(String title, Priority priority) throws IOException {
        List<Task> tasks = repository.load();
        int nextId = tasks.stream().mapToInt(Task::id).max().orElse(0) + 1;
        Task result = new Task(nextId, title.trim(), priority, false, Instant.now(clock));
        tasks.add(result);
        repository.save(tasks);
        return result;
    }

    public List<Task> list(String filter) throws IOException {
        List<Task> tasks = repository.load();
        return tasks.stream()
            .filter(t -> switch (filter.toLowerCase(Locale.ROOT)) {
                case "all" -> true;
                case "open" -> !t.completed();
                case "done" -> t.completed();
                default -> throw new IllegalArgumentException("Filter must be all, open, or done");
            })
            .sorted(Comparator.comparing(Task::completed).thenComparing(Task::priority, Comparator.reverseOrder()).thenComparingInt(Task::id))
            .collect(Collectors.toList());
    }

    public void complete(int id) throws IOException {
        List<Task> tasks = repository.load();
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).id() == id) {
                if (tasks.get(i).completed()) throw new IllegalArgumentException("Task is already completed");
                tasks.set(i, tasks.get(i).complete());
                repository.save(tasks);
                return;
            }
        }
        throw new IllegalArgumentException("Task not found: " + id);
    }

    public void delete(int id) throws IOException {
        List<Task> tasks = repository.load();
        if (!tasks.removeIf(t -> t.id() == id)) throw new IllegalArgumentException("Task not found: " + id);
        repository.save(tasks);
    }

    public String stats() throws IOException {
        List<Task> tasks = repository.load();
        long done = tasks.stream().filter(Task::completed).count();
        long highOpen = tasks.stream().filter(t -> !t.completed() && t.priority() == Priority.HIGH).count();
        return "Total: %d | Open: %d | Completed: %d | High priority open: %d"
            .formatted(tasks.size(), tasks.size() - done, done, highOpen);
    }
}
