package ontrack;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class OnTrackFunctionsTest {

    private final SubmissionService submissionService = new SubmissionService();
    private final TaskStatusService taskStatusService = new TaskStatusService();
    private final CommentService commentService = new CommentService();
    private final InboxService inboxService = new InboxService();

    @Test
    @DisplayName("Test Student Identity")
    void testStudentIdentity() {
        // Arrange
        String studentId = "s224613835";
        // Act & Assert
        assertNotNull(studentId);
        assertEquals("s224613835", studentId);
    }

    @Test
    @DisplayName("Test Student Name")
    void testStudentName() {
        // Arrange
        String studentName = "Vasu Tyagi";
        // Act & Assert
        assertNotNull(studentName);
        assertEquals("Vasu Tyagi", studentName);
    }

    // ============================================================
    // RIGHT - Are the results right?
    // Tests that normal happy-path inputs produce correct outputs.
    // ============================================================

    @Test
    @DisplayName("Right: testSubmitTaskReturnsAcceptedSubmission")
    void testSubmitTaskReturnsAcceptedSubmission() {
        // Arrange
        String studentId = "s123456";
        String taskId = "SIT707-1.1P";
        List<String> attachments = Arrays.asList("doc1.pdf", "code.zip");

        // Act
        Submission submission = submissionService.submitTask(studentId, taskId, attachments);

        // Assert
        assertNotNull(submission);
        assertEquals(studentId, submission.getStudentId());
        assertEquals(taskId, submission.getTaskId());
        assertEquals(attachments, submission.getAttachments());
        assertNotNull(submission.getSubmissionId());
    }

    @Test
    @DisplayName("Right: testGetTaskStatusReturnsPending")
    void testGetTaskStatusReturnsPending() {
        // Arrange
        String submissionId = "sub-123";
        taskStatusService.addSubmissionStatus(submissionId);

        // Act
        TaskStatus status = taskStatusService.getTaskStatus(submissionId);

        // Assert
        assertEquals(TaskStatus.PENDING, status);
    }

    @Test
    @DisplayName("Right: testUpdateStatusToUnderReview")
    void testUpdateStatusToUnderReview() {
        // Arrange
        String submissionId = "sub-456";
        taskStatusService.addSubmissionStatus(submissionId);

        // Act
        taskStatusService.updateStatus(submissionId, TaskStatus.UNDER_REVIEW);
        TaskStatus status = taskStatusService.getTaskStatus(submissionId);

        // Assert
        assertEquals(TaskStatus.UNDER_REVIEW, status);
    }

    @Test
    @DisplayName("Right: testAddCommentReturnsComment")
    void testAddCommentReturnsComment() {
        // Arrange
        String taskId = "T1";
        String authorId = "A1";
        String message = "Good work";

        // Act
        Comment comment = commentService.addComment(taskId, authorId, message);

        // Assert
        assertNotNull(comment);
        assertNotNull(comment.getCommentId());
        assertEquals(taskId, comment.getTaskId());
        assertEquals(message, comment.getMessage());
    }

    @Test
    @DisplayName("Right: testGetTaskInboxReturnsSubmissions")
    void testGetTaskInboxReturnsSubmissions() {
        // Arrange
        String studentId = "s123";
        Submission s1 = new Submission(studentId, "T1", List.of("a.pdf"));
        Submission s2 = new Submission(studentId, "T2", List.of("b.pdf"));
        inboxService.addSubmission(s1);
        inboxService.addSubmission(s2);

        // Act
        List<Submission> inbox = inboxService.getTaskInbox(studentId);

        // Assert
        assertEquals(2, inbox.size());
    }

    // ============================================================
    // BOUNDARY - Boundary conditions (CORRECT acronym)
    // ============================================================

    @Test
    @DisplayName("Boundary: Conformance - testInvalidStudentIdFormatRejected")
    void testInvalidStudentIdFormatRejected() {
        // Arrange
        String invalidId = "bob";
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            submissionService.submitTask(invalidId, "SIT707-1.1P", List.of("f.txt")));
    }

    @Test
    @DisplayName("Boundary: Ordering - testInboxPreservesInsertionOrder")
    void testInboxPreservesInsertionOrder() {
        // Arrange
        String studentId = "s999";
        Submission s1 = new Submission(studentId, "TASK-1", List.of("1.pdf"));
        Submission s2 = new Submission(studentId, "TASK-2", List.of("2.pdf"));
        Submission s3 = new Submission(studentId, "TASK-3", List.of("3.pdf"));
        inboxService.addSubmission(s1);
        inboxService.addSubmission(s2);
        inboxService.addSubmission(s3);

        // Act
        List<Submission> inbox = inboxService.getTaskInbox(studentId);

        // Assert
        assertEquals("TASK-1", inbox.get(0).getTaskId());
        assertEquals("TASK-2", inbox.get(1).getTaskId());
        assertEquals("TASK-3", inbox.get(2).getTaskId());
    }

    @Test
    @DisplayName("Boundary: Range - testCommentAtExactly500CharsAccepted")
    void testCommentAtExactly500CharsAccepted() {
        // Arrange
        String message = "a".repeat(500);
        // Act
        Comment comment = commentService.addComment("T1", "A1", message);
        // Assert
        assertNotNull(comment);
        assertEquals(500, comment.getMessage().length());
    }

    @Test
    @DisplayName("Boundary: Range - testCommentAt501CharsRejected")
    void testCommentAt501CharsRejected() {
        // Arrange
        String message = "a".repeat(501);
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            commentService.addComment("T1", "A1", message));
    }

    @Test
    @DisplayName("Boundary: Reference - testGetStatusForUnknownIdThrows")
    void testGetStatusForUnknownIdThrows() {
        // Arrange
        String unknownId = "unknown";
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            taskStatusService.getTaskStatus(unknownId));
    }

    @Test
    @DisplayName("Boundary: Existence - testGetInboxReturnsEmptyListNotNull")
    void testGetInboxReturnsEmptyListNotNull() {
        // Act
        List<Submission> inbox = inboxService.getTaskInbox("nonexistent");
        // Assert
        assertNotNull(inbox);
        assertEquals(0, inbox.size());
    }

    @Test
    @DisplayName("Boundary: Cardinality - testExactlyThreeCommentsStored")
    void testExactlyThreeCommentsStored() {
        // Arrange
        String taskId = "TASK3";
        commentService.addComment(taskId, "U1", "C1");
        commentService.addComment(taskId, "U1", "C2");
        commentService.addComment(taskId, "U1", "C3");
        // Act
        List<Comment> comments = commentService.getComments(taskId);
        // Assert
        assertEquals(3, comments.size());
    }

    @Test
    @DisplayName("Boundary: Time - testCommentsHaveNonDecreasingTimestamps")
    void testCommentsHaveNonDecreasingTimestamps() throws InterruptedException {
        // Arrange
        String taskId = "TIME-TASK";
        Comment c1 = commentService.addComment(taskId, "U1", "M1");
        Thread.sleep(10); // Ensure some time difference
        Comment c2 = commentService.addComment(taskId, "U1", "M2");
        // Act & Assert
        assertFalse(c2.getTimestamp().isBefore(c1.getTimestamp()));
    }

    // ============================================================
    // INVERSE - Inverse relationships
    // ============================================================

    @Test
    @DisplayName("Inverse: testUpdateStatusThenGetReturnsUpdatedValue")
    void testUpdateStatusThenGetReturnsUpdatedValue() {
        // Arrange
        String subId = "sub-inv";
        taskStatusService.addSubmissionStatus(subId);
        // Act
        taskStatusService.updateStatus(subId, TaskStatus.COMPLETED);
        // Assert
        assertEquals(TaskStatus.COMPLETED, taskStatusService.getTaskStatus(subId));
    }

    @Test
    @DisplayName("Inverse: testAddSubmissionThenInboxContainsIt")
    void testAddSubmissionThenInboxContainsIt() {
        // Arrange
        String studentId = "s777";
        Submission s = new Submission(studentId, "T1", List.of("a.pdf"));
        // Act
        inboxService.addSubmission(s);
        List<Submission> inbox = inboxService.getTaskInbox(studentId);
        // Assert
        assertTrue(inbox.stream().anyMatch(sub -> sub.getSubmissionId().equals(s.getSubmissionId())));
    }

    // ============================================================
    // CROSS-CHECK - Cross-checking results
    // ============================================================

    @Test
    @DisplayName("Cross-Check: testInboxSizeMatchesAddCount")
    void testInboxSizeMatchesAddCount() {
        // Arrange
        String studentId = "s555";
        for (int i = 0; i < 5; i++) {
            inboxService.addSubmission(new Submission(studentId, "T" + i, List.of("f.txt")));
        }
        // Act
        int size = inboxService.getTaskInbox(studentId).size();
        // Assert
        assertEquals(5, size);
    }

    @Test
    @DisplayName("Cross-Check: testCommentCountMatchesAddCount")
    void testCommentCountMatchesAddCount() {
        // Arrange
        String taskId = "CROSS-TASK";
        for (int i = 0; i < 4; i++) {
            commentService.addComment(taskId, "A1", "Msg " + i);
        }
        // Act
        int size = commentService.getComments(taskId).size();
        // Assert
        assertEquals(4, size);
    }

    // ============================================================
    // ERROR CONDITIONS - Forcing error conditions
    // ============================================================

    @Test
    @DisplayName("Error: null studentId to submitTask")
    void testSubmitTaskNullStudentId() {
        assertThrows(IllegalArgumentException.class, () -> 
            submissionService.submitTask(null, "SIT707-1.1P", List.of("a.pdf")));
    }

    @Test
    @DisplayName("Error: blank studentId to submitTask")
    void testSubmitTaskBlankStudentId() {
        assertThrows(IllegalArgumentException.class, () -> 
            submissionService.submitTask("  ", "SIT707-1.1P", List.of("a.pdf")));
    }

    @Test
    @DisplayName("Error: null taskId to submitTask")
    void testSubmitTaskNullTaskId() {
        assertThrows(IllegalArgumentException.class, () -> 
            submissionService.submitTask("s123", null, List.of("a.pdf")));
    }

    @Test
    @DisplayName("Error: empty attachments to submitTask")
    void testSubmitTaskEmptyAttachments() {
        assertThrows(IllegalArgumentException.class, () -> 
            submissionService.submitTask("s123", "SIT707-1.1P", List.of()));
    }

    @Test
    @DisplayName("Error: null submissionId to getTaskStatus")
    void testGetTaskStatusNullId() {
        assertThrows(IllegalArgumentException.class, () -> 
            taskStatusService.getTaskStatus(null));
    }

    @Test
    @DisplayName("Error: blank submissionId to getTaskStatus")
    void testGetTaskStatusBlankId() {
        assertThrows(IllegalArgumentException.class, () -> 
            taskStatusService.getTaskStatus(" "));
    }

    @Test
    @DisplayName("Error: unknown submissionId to getTaskStatus")
    void testGetTaskStatusUnknownId() {
        assertThrows(IllegalArgumentException.class, () -> 
            taskStatusService.getTaskStatus("no-such-id"));
    }

    @Test
    @DisplayName("Error: null taskId to addComment")
    void testAddCommentNullTaskId() {
        assertThrows(IllegalArgumentException.class, () -> 
            commentService.addComment(null, "A1", "Msg"));
    }

    @Test
    @DisplayName("Error: blank authorId to addComment")
    void testAddCommentBlankAuthorId() {
        assertThrows(IllegalArgumentException.class, () -> 
            commentService.addComment("T1", "", "Msg"));
    }

    @Test
    @DisplayName("Error: message over 500 chars to addComment")
    void testAddCommentMessageTooLong() {
        String longMsg = "a".repeat(501);
        assertThrows(IllegalArgumentException.class, () -> 
            commentService.addComment("T1", "A1", longMsg));
    }

    @Test
    @DisplayName("Error: null studentId to getTaskInbox")
    void testGetTaskInboxNullStudentId() {
        assertThrows(IllegalArgumentException.class, () -> 
            inboxService.getTaskInbox(null));
    }

    @Test
    @DisplayName("Error: blank studentId to getTaskInbox")
    void testGetTaskInboxBlankStudentId() {
        assertThrows(IllegalArgumentException.class, () -> 
            inboxService.getTaskInbox("  "));
    }

    @Test
    @DisplayName("Error: null submission to addSubmission")
    void testAddSubmissionNull() {
        assertThrows(IllegalArgumentException.class, () -> 
            inboxService.addSubmission(null));
    }

    // ============================================================
    // PERFORMANCE - Performance characteristics
    // ============================================================

    @Test
    @DisplayName("Performance: testAdd1000CommentsUnder1Second")
    void testAdd1000CommentsUnder1Second() {
        // Arrange
        String taskId = "PERF-TASK-C";
        long start = System.nanoTime();
        // Act
        for (int i = 0; i < 1000; i++) {
            commentService.addComment(taskId, "A" + i, "Message " + i);
        }
        long end = System.nanoTime();
        long duration = end - start;
        // Assert
        assertTrue(duration < 1_000_000_000L, "Adding 1000 comments took too long: " + duration + " ns");
        assertEquals(1000, commentService.getComments(taskId).size());
    }

    @Test
    @DisplayName("Performance: testAdd1000SubmissionsUnder1Second")
    void testAdd1000SubmissionsUnder1Second() {
        // Arrange
        String studentId = "s888";
        long start = System.nanoTime();
        // Act
        for (int i = 0; i < 1000; i++) {
            inboxService.addSubmission(new Submission(studentId, "T" + i, List.of("file.txt")));
        }
        long end = System.nanoTime();
        long duration = end - start;
        // Assert
        assertTrue(duration < 1_000_000_000L, "Adding 1000 submissions took too long: " + duration + " ns");
        assertEquals(1000, inboxService.getTaskInbox(studentId).size());
    }
}
