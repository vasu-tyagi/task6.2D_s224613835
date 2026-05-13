package ontrack;

import java.time.Instant;
import java.util.UUID;

public class Comment {
    private final String commentId;
    private final String taskId;
    private final String authorId;
    private final String message;
    private final Instant timestamp;

    public Comment(String taskId, String authorId, String message) {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("taskId must not be null or blank");
        }
        if (authorId == null || authorId.isBlank()) {
            throw new IllegalArgumentException("authorId must not be null or blank");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message must not be null or blank");
        }
        if (message.length() > 500) {
            throw new IllegalArgumentException("message must not exceed 500 characters");
        }
        this.commentId = UUID.randomUUID().toString();
        this.taskId = taskId;
        this.authorId = authorId;
        this.message = message;
        this.timestamp = Instant.now();
    }

    public String getCommentId() {
        return commentId;
    }

    public String getTaskId() {
        return taskId;
    }

    public String getAuthorId() {
        return authorId;
    }

    public String getMessage() {
        return message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
