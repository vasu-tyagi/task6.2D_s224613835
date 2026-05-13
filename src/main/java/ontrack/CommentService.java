package ontrack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommentService {
    private final Map<String, List<Comment>> taskComments = new HashMap<>();

    public Comment addComment(String taskId, String authorId, String message) {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("taskId must not be null or blank");
        }
        if (authorId == null || authorId.isBlank()) {
            throw new IllegalArgumentException("authorId must not be null or blank");
        }
        if (message == null || message.isBlank() || message.length() > 500) {
            throw new IllegalArgumentException("message must not be null, blank, or over 500 characters");
        }

        Comment comment = new Comment(taskId, authorId, message);
        taskComments.computeIfAbsent(taskId, k -> new ArrayList<>()).add(comment);
        return comment;
    }

    public List<Comment> getComments(String taskId) {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("taskId must not be null or blank");
        }
        return taskComments.getOrDefault(taskId, new ArrayList<>());
    }
}
