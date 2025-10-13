package au.edu.sydney.uni.trackerbackend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testUserConstructorWithAllParameters() {
        // Given
        String email = "test@example.com";
        String firstName = "John";
        String lastName = "Doe";
        String currencyCode = "USD";
        String passwordHash = "hashedPassword123";

        // When
        User user = new User(email, firstName, lastName, currencyCode, passwordHash);

        // Then
        assertEquals(email, user.getEmail());
        assertEquals(firstName, user.getFirstName());
        assertEquals(lastName, user.getLastName());
        assertEquals(currencyCode, user.getCurrencyCode());
        assertEquals(passwordHash, user.getPasswordHash());
    }

    @Test
    void testUserNoArgsConstructor() {
        // When
        User user = new User();

        // Then
        assertNotNull(user);
        assertEquals("AUD", user.getCurrencyCode()); // Default value
    }

    @Test
    void testUserSettersAndGetters() {
        // Given
        User user = new User();
        String email = "jane@example.com";
        String firstName = "Jane";
        String lastName = "Smith";
        String currencyCode = "EUR";
        String passwordHash = "newHashedPassword";

        // When
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setCurrencyCode(currencyCode);
        user.setPasswordHash(passwordHash);

        // Then
        assertEquals(email, user.getEmail());
        assertEquals(firstName, user.getFirstName());
        assertEquals(lastName, user.getLastName());
        assertEquals(currencyCode, user.getCurrencyCode());
        assertEquals(passwordHash, user.getPasswordHash());
    }

    @Test
    void testUserDefaultCurrencyCode() {
        // When
        User user = new User();

        // Then
        assertEquals("AUD", user.getCurrencyCode());
    }

    @Test
    void testUserInheritanceFromBaseModel() {
        // Given
        User user = new User();

        // Then
        assertInstanceOf(BaseModel.class, user);
    }
}