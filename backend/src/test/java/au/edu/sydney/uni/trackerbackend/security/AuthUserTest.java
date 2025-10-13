package au.edu.sydney.uni.trackerbackend.security;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class AuthUserTest {

    @Test
    void testAuthUserConstructorAndGetters() {
        // Given
        Long id = 1L;
        Set<String> roles = Set.of("USER", "ADMIN");

        // When
        AuthUser authUser = new AuthUser(id, roles);

        // Then
        assertEquals(id, authUser.id());
        assertEquals(roles, authUser.roles());
    }

    @Test
    void testAuthUserWithEmptyRoles() {
        // Given
        Long id = 2L;
        Set<String> roles = Set.of();

        // When
        AuthUser authUser = new AuthUser(id, roles);

        // Then
        assertEquals(id, authUser.id());
        assertTrue(authUser.roles().isEmpty());
    }

    @Test
    void testAuthUserWithNullRoles() {
        // Given
        Long id = 3L;
        Set<String> roles = null;

        // When
        AuthUser authUser = new AuthUser(id, roles);

        // Then
        assertEquals(id, authUser.id());
        assertNull(authUser.roles());
    }

    @Test
    void testAuthUserEquality() {
        // Given
        AuthUser authUser1 = new AuthUser(1L, Set.of("USER"));
        AuthUser authUser2 = new AuthUser(1L, Set.of("USER"));

        // Then
        assertEquals(authUser1, authUser2);
        assertEquals(authUser1.hashCode(), authUser2.hashCode());
    }

    @Test
    void testAuthUserInequality() {
        // Given
        AuthUser authUser1 = new AuthUser(1L, Set.of("USER"));
        AuthUser authUser2 = new AuthUser(2L, Set.of("ADMIN"));

        // Then
        assertNotEquals(authUser1, authUser2);
    }

    @Test
    void testAuthUserToString() {
        // Given
        AuthUser authUser = new AuthUser(1L, Set.of("USER", "ADMIN"));

        // When
        String toString = authUser.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("1"));
        assertTrue(toString.contains("USER") || toString.contains("ADMIN"));
    }
}