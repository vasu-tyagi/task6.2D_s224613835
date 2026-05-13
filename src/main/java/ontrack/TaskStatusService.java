package ontrack;

import java.util.HashMap;
import java.util.Map;

public class TaskStatusService {
    private final Map<String, TaskStatus> statuses = new HashMap<>();

    public TaskStatus getTaskStatus(String submissionId) {
        if (submissionId == null || submissionId.isBlank()) {
            throw new IllegalArgumentException("submissionId must not be null or blank");
        }
        if (!statuses.containsKey(submissionId)) {
            throw new IllegalArgumentException("Submission not found");
        }
        return statuses.get(submissionId);
    }

    public void updateStatus(String submissionId, TaskStatus newStatus) {
        if (submissionId == null || submissionId.isBlank()) {
            throw new IllegalArgumentException("submissionId must not be null or blank");
        }
        if (!statuses.containsKey(submissionId)) {
            throw new IllegalArgumentException("Submission not found");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("newStatus must not be null");
        }
        statuses.put(submissionId, newStatus);
    }

    public void addSubmissionStatus(String submissionId) {
        if (submissionId == null || submissionId.isBlank()) {
            throw new IllegalArgumentException("submissionId must not be null or blank");
        }
        statuses.put(submissionId, TaskStatus.PENDING);
    }
}
