package ontrack;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InboxService {
    private final List<Submission> submissions = new ArrayList<>();

    public void addSubmission(Submission s) {
        if (s == null) {
            throw new IllegalArgumentException("Submission must not be null");
        }
        submissions.add(s);
    }

    public List<Submission> getTaskInbox(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("studentId must not be null or blank");
        }
        return submissions.stream()
                .filter(s -> s.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }
}
