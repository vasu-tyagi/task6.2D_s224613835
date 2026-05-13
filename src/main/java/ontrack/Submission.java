package ontrack;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class Submission {
    private final String submissionId;
    private final String studentId;
    private final String taskId;
    private final List<String> attachments;
    private final Instant timestamp;

    public Submission(String studentId, String taskId, List<String> attachments) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("studentId must not be null or blank");
        }
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("taskId must not be null or blank");
        }
        if (attachments == null || attachments.isEmpty()) {
            throw new IllegalArgumentException("attachments must not be null or empty");
        }
        this.submissionId = UUID.randomUUID().toString();
        this.studentId = studentId;
        this.taskId = taskId;
        this.attachments = List.copyOf(attachments);
        this.timestamp = Instant.now();
    }

    public String getSubmissionId() {
        return submissionId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getTaskId() {
        return taskId;
    }

    public List<String> getAttachments() {
        return attachments;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Submission{" +
                "submissionId='" + submissionId + '\'' +
                ", studentId='" + studentId + '\'' +
                ", taskId='" + taskId + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
