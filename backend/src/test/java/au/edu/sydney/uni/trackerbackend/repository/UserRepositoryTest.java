package au.edu.sydney.uni.trackerbackend.repository;

import au.edu.sydney.uni.trackerbackend.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@TestPropertySource(locations = "classpath:application-test.properties")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    // @Test
    // void testFindByEmailExists() {
    // // Given
    // User user = new User("test@example.com", "John", "Doe", "USD",
    // "hashedPassword");
    // entityManager.persistAndFlush(user);

    // // When
    // Optional<User> found = userRepository.findByEmail("test@example.com");

    // // Then
    // assertTrue(found.isPresent());
    // assertEquals("test@example.com", found.get().getEmail());
    // assertEquals("John", found.get().getFirstName());
    // assertEquals("Doe", found.get().getLastName());
    // }

    // @Test
    // void testFindByEmailNotExists() {
    // // When
    // Optional<User> found = userRepository.findByEmail("nonexistent@example.com");

    // // Then
    // assertFalse(found.isPresent());
    // }

    // @Test
    // void testExistsByEmailTrue() {
    // // Given
    // User user = new User("exists@example.com", "Jane", "Smith", "EUR",
    // "password123");
    // entityManager.persistAndFlush(user);

    // // When
    // boolean exists = userRepository.existsByEmail("exists@example.com");

    // // Then
    // assertTrue(exists);
    // }

    // @Test
    // void testExistsByEmailFalse() {
    // // When
    // boolean exists = userRepository.existsByEmail("notexists@example.com");

    // // Then
    // assertFalse(exists);
    // }

    // @Test
    // void testSaveUser() {
    // // Given
    // User user = new User("save@example.com", "Alice", "Johnson", "GBP",
    // "securePassword");

    // // When
    // User saved = userRepository.save(user);

    // // Then
    // assertNotNull(saved.getId());
    // assertEquals("save@example.com", saved.getEmail());
    // assertEquals("Alice", saved.getFirstName());
    // assertEquals("Johnson", saved.getLastName());
    // assertEquals("GBP", saved.getCurrencyCode());
    // }

    // @Test
    // void testFindByEmailCaseInsensitive() {
    // // Given
    // User user = new User("CaseSensitive@Example.Com", "Test", "User", "USD",
    // "password");
    // entityManager.persistAndFlush(user);

    // // When
    // Optional<User> found =
    // userRepository.findByEmail("CaseSensitive@Example.Com");

    // // Then
    // assertTrue(found.isPresent());
    // assertEquals("CaseSensitive@Example.Com", found.get().getEmail());
    // }
}