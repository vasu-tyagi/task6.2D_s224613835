package ontrack;

import java.util.List;

public class SubmissionService {
    public Submission submitTask(String studentId, String taskId, List<String> attachments) {
        if (studentId == null || !studentId.matches("s\\d+")) {
            throw new IllegalArgumentException("Invalid student id");
        }
        if (taskId == null || !taskId.matches("[A-Z]+\\d+-\\d+\\.\\d+[A-Z]")) {
            throw new IllegalArgumentException("Invalid task id");
        }
        if (attachments == null || attachments.isEmpty()) {
            throw new IllegalArgumentException("attachments must not be empty");
        }
        return new Submission(studentId, taskId, attachments);
    }
}
