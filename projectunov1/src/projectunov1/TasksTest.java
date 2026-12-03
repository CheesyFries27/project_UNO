
package projectunov1;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;

class TasksTest {

    private Tasks task;

    @BeforeEach
    void setUp() {
        task = new Tasks(
            "Finish Homework",
            "Complete Java assignment",
            2,
            LocalDate.of(2026, 12, 5),
            1,
            2
        );
    }

    @Test
    void testTaskCreation() {
        assertEquals("Finish Homework", task.getTitle());
        assertEquals("Complete Java assignment", task.getDescription());
        assertEquals(2, task.getPriority());
        assertEquals(LocalDate.of(2026, 12, 5), task.getDueDate());
        assertEquals(1, task.getCreatedBy());
        assertEquals(2, task.getAssignedTo());
        assertFalse(task.isCompleted());
    }

    @Test
    void testMarkComplete() {
        task.markComplete();
        assertTrue(task.isCompleted());
    }

    @Test
    void testEditTitle() {
        task.setTitle("Study for Final");
        assertEquals("Study for Final", task.getTitle());
    }

    @Test
    void testEmptyTitle() {
        assertThrows(IllegalArgumentException.class, () -> {
            task.setTitle("");
        });
    }

    @Test
    void testChangePriority() {
        task.setPriority(3);
        assertEquals(3, task.getPriority());
    }

    @Test
    void testChangeAssignee() {
        task.setAssignedTo(3);
        assertEquals(3, task.getAssignedTo());
    }

    @Test
    void testOptionalDueDate() {
        task.setDueDate(null);
        assertNull(task.getDueDate());
    }

    @Test
    void testToString() {
        assertEquals("Finish Homework", task.toString());

        task.markComplete();

        assertEquals("Finish Homework (Completed)", task.toString());
    }
}
