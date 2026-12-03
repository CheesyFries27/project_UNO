
package projectunov1;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
            "testUser",
            "password123",
            "test@example.com"
        );
    }

    @Test
    void testUserCreation() {
        assertEquals("testUser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
    }

    @Test
    void testCorrectPassword() {
        assertTrue(user.checkPassword("password123"));
    }

    @Test
    void testIncorrectPassword() {
        assertFalse(user.checkPassword("wrongPassword"));
    }

    @Test
    void testPasswordHashing() {
        assertNotEquals("password123", user.getPasswordHash());
    }

    @Test
    void testShortPassword() {
        assertThrows(IllegalArgumentException.class, () -> {
            user.setPassword("123");
        });
    }

    @Test
    void testEmptyUsername() {
        assertThrows(IllegalArgumentException.class, () -> {
            user.setUsername("");
        });
    }

    @Test
    void testChangeEmail() {
        user.setEmail("new@example.com");
        assertEquals("new@example.com", user.getEmail());
    }

    @Test
    void testChangePassword() {
        user.setPassword("newPassword");

        assertTrue(user.checkPassword("newPassword"));
        assertFalse(user.checkPassword("password123"));
    }

    @Test
    void testPasswordSalt() {
        User secondUser = new User(
            "secondUser",
            "password123",
            "second@example.com"
        );

        assertNotEquals(
            user.getPasswordHash(),
            secondUser.getPasswordHash()
        );
    }
}
