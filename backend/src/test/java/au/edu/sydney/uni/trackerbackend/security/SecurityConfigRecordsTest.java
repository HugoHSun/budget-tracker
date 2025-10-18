package au.edu.sydney.uni.trackerbackend.security;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigRecordsTest {

    @Test
    void testJwtPropsRecord() {
        // Given
        String issuer = "test-issuer";
        String secret = "test-secret-key";
        long accessTtl = 900L;
        long refreshTtl = 86400L;

        // When
        JwtProps props = new JwtProps(issuer, secret, accessTtl, refreshTtl);

        // Then
        assertEquals(issuer, props.issuer());
        assertEquals(secret, props.secret());
        assertEquals(accessTtl, props.accessTtlSeconds());
        assertEquals(refreshTtl, props.refreshTtlSeconds());
    }

    @Test
    void testJwtPropsRecordEquality() {
        // Given
        JwtProps props1 = new JwtProps("issuer", "secret", 900L, 86400L);
        JwtProps props2 = new JwtProps("issuer", "secret", 900L, 86400L);
        JwtProps props3 = new JwtProps("different", "secret", 900L, 86400L);

        // Then
        assertEquals(props1, props2);
        assertEquals(props1.hashCode(), props2.hashCode());
        assertNotEquals(props1, props3);
        assertNotEquals(props1.hashCode(), props3.hashCode());
    }

    @Test
    void testJwtPropsRecordToString() {
        // Given
        JwtProps props = new JwtProps("issuer", "secret", 900L, 86400L);

        // When
        String toString = props.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("issuer"));
        assertTrue(toString.contains("secret"));
        assertTrue(toString.contains("900"));
        assertTrue(toString.contains("86400"));
    }

    @Test
    void testCorsPropsRecord() {
        // Given
        String allowedOrigins = "http://localhost:3000";

        // When
        CorsProps props = new CorsProps(allowedOrigins);

        // Then
        assertEquals(allowedOrigins, props.allowedOrigins());
    }

    @Test
    void testCorsPropsRecordEquality() {
        // Given
        CorsProps props1 = new CorsProps("http://localhost:3000");
        CorsProps props2 = new CorsProps("http://localhost:3000");
        CorsProps props3 = new CorsProps("http://localhost:8080");

        // Then
        assertEquals(props1, props2);
        assertEquals(props1.hashCode(), props2.hashCode());
        assertNotEquals(props1, props3);
        assertNotEquals(props1.hashCode(), props3.hashCode());
    }

    @Test
    void testCorsPropsRecordToString() {
        // Given
        CorsProps props = new CorsProps("http://localhost:3000");

        // When
        String toString = props.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("http://localhost:3000"));
    }

    @Test
    void testAuthUserRecord() {
        // Given
        Long id = 123L;
        Set<String> roles = Set.of("USER", "ADMIN");

        // When
        AuthUser authUser = new AuthUser(id, roles);

        // Then
        assertEquals(id, authUser.id());
        assertEquals(roles, authUser.roles());
    }

    @Test
    void testAuthUserRecordEquality() {
        // Given
        Set<String> roles = Set.of("USER");
        AuthUser user1 = new AuthUser(1L, roles);
        AuthUser user2 = new AuthUser(1L, roles);
        AuthUser user3 = new AuthUser(2L, roles);

        // Then
        assertEquals(user1, user2);
        assertEquals(user1.hashCode(), user2.hashCode());
        assertNotEquals(user1, user3);
        assertNotEquals(user1.hashCode(), user3.hashCode());
    }

    @Test
    void testAuthUserRecordToString() {
        // Given
        AuthUser authUser = new AuthUser(123L, Set.of("USER"));

        // When
        String toString = authUser.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("123"));
        assertTrue(toString.contains("USER"));
    }

    @Test
    void testAuthUserWithNullRoles() {
        // Given & When
        AuthUser authUser = new AuthUser(123L, null);

        // Then
        assertEquals(123L, authUser.id());
        assertNull(authUser.roles());
    }

    @Test
    void testAuthUserWithEmptyRoles() {
        // Given
        Set<String> emptyRoles = Set.of();

        // When
        AuthUser authUser = new AuthUser(456L, emptyRoles);

        // Then
        assertEquals(456L, authUser.id());
        assertEquals(emptyRoles, authUser.roles());
        assertTrue(authUser.roles().isEmpty());
    }
}