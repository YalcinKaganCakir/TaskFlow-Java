package taskflow;

import java.time.Instant;

public record Task(int id, String title, Priority priority, boolean completed, Instant createdAt) {
    public Task {
        if (id <= 0) throw new IllegalArgumentException("Task ID must be positive");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Task title cannot be blank");
        if (title.length() > 200) throw new IllegalArgumentException("Task title must have at most 200 characters");
        if (priority == null || createdAt == null) throw new IllegalArgumentException("Missing task fields");
    }

    public Task complete() { return new Task(id, title, priority, true, createdAt); }
}
