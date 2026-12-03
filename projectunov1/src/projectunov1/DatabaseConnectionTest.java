
package projectunov1;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

class DatabaseConnectionTest {
	/*
	 * IMPORTANT: make sure it doesnt change the actual database so change the connect() method
	 * to this before running thx! - eddie
	 * public static Connection connect() throws SQLException {
    return DriverManager.getConnection(
        System.getProperty(
            "database.url",
            "jdbc:sqlite:src/projectunov1/database.db"
        )
    );
}
	 */

    @TempDir
    Path tempDir;

    private int userId;
    private int secondUserId;
    private String previousUrl;

    @BeforeEach
    void setUp() {
        previousUrl = System.getProperty("database.url");

        System.setProperty(
            "database.url",
            "jdbc:sqlite:" + tempDir.resolve("test.db")
        );

        DatabaseConnection.main(new String[0]);

        userId = DatabaseConnection.registerUser(
            "testUser", "password123", "test@example.com"
        );

        secondUserId = DatabaseConnection.registerUser(
            "secondUser", "password456", "second@example.com"
        );

        assertTrue(userId > 0);
        assertTrue(secondUserId > 0);
    }

    @AfterEach
    void tearDown() {
        if (previousUrl == null) {
            System.clearProperty("database.url");
        } else {
            System.setProperty("database.url", previousUrl);
        }
    }

    @Test
    void testRegisterUser() {
        int id = DatabaseConnection.registerUser(
            "newUser", "password789", "new@example.com"
        );

        assertTrue(id > 0);
    }

    @Test
    void testValidLogin() {
        int id = DatabaseConnection.validateUser(
            "testUser", "password123"
        );

        assertEquals(userId, id);
    }

    @Test
    void testInvalidLogin() {
        int id = DatabaseConnection.validateUser(
            "testUser", "incorrectPassword"
        );

        assertEquals(-1, id);
    }

    @Test
    void testDuplicateUsername() {
        int id = DatabaseConnection.registerUser(
            "testUser", "anotherPassword", "other@example.com"
        );

        assertEquals(-1, id);
    }

    @Test
    void testAddAndRetrieveTask() throws Exception {
        int taskId = DatabaseConnection.addTask(
            "Finish Project", userId
        );

        assertTrue(taskId > 0);

        Tasks task = DatabaseConnection.getTask(
            taskId, userId
        );

        assertNotNull(task);
        assertEquals("Finish Project", task.getTitle());
    }

    @Test
    void testDeleteTask() throws Exception {
        int taskId = DatabaseConnection.addTask(
            "Delete Me", userId
        );

        assertTrue(taskId > 0);
        assertTrue(DatabaseConnection.deleteTask(taskId, userId));

        assertNull(DatabaseConnection.getTask(taskId, userId));
    }

    @Test
    void testUpdateTask() throws Exception {
        int taskId = DatabaseConnection.addTask(
            "Original Title", userId
        );

        assertTrue(taskId > 0);

        Tasks task = DatabaseConnection.getTask(taskId, userId);

        task.setTitle("Updated Title");
        task.setPriority(3);

        assertTrue(DatabaseConnection.updateTask(task, userId));

        Tasks updated = DatabaseConnection.getTask(taskId, userId);

        assertEquals("Updated Title", updated.getTitle());
        assertEquals(3, updated.getPriority());
    }

    @Test
    void testAssignedTask() throws Exception {
        int taskId = DatabaseConnection.addTask(
            "Group Project",
            "Complete presentation",
            3,
            userId,
            secondUserId,
            LocalDate.of(2026, 12, 5),
            false
        );

        assertTrue(taskId > 0);

        List<Tasks> tasks =
            DatabaseConnection.getTasks(secondUserId);

        assertTrue(tasks.stream().anyMatch(
            task -> task.getId() == taskId
        ));
    }

    @Test
    void testUnauthorizedDeletion() throws Exception {
        int taskId = DatabaseConnection.addTask(
            "Private Task", userId
        );

        assertTrue(taskId > 0);

        assertFalse(DatabaseConnection.deleteTask(
            taskId, secondUserId
        ));

        assertNotNull(DatabaseConnection.getTask(taskId, userId));
    }
}
