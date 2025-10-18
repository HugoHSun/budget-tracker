package au.edu.sydney.uni.trackerbackend.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private JwtProps jwtProps;

    @BeforeEach
    void setUp() {
        jwtProps = new JwtProps(
                "test-issuer",
                "test-secret-key-that-is-long-enough-for-hmac-256-algorithm",
                900, // 15 minutes
                604800 // 7 days
        );
        jwtService = new JwtService(jwtProps);
        jwtService.init(); // Call @PostConstruct method manually
    }

    @Test
    void testGenerateAccessToken() {
        // Given
        long userId = 1L;
        Set<String> roles = Set.of("USER", "ADMIN");

        // When
        String token = jwtService.generateAccessToken(userId, roles);

        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.contains("."));
    }

    @Test
    void testGenerateRefreshToken() {
        // Given
        long userId = 1L;

        // When
        String token = jwtService.generateRefreshToken(userId);

        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.contains("."));
    }

    @Test
    void testValidateAccessTokenValid() {
        // Given
        long userId = 1L;
        Set<String> roles = Set.of("USER");
        String token = jwtService.generateAccessToken(userId, roles);

        // When
        boolean isValid = jwtService.validateAccess(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    void testValidateAccessTokenInvalid() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        boolean isValid = jwtService.validateAccess(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testValidateRefreshTokenValid() {
        // Given
        long userId = 1L;
        String token = jwtService.generateRefreshToken(userId);

        // When
        boolean isValid = jwtService.validateRefresh(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    void testValidateRefreshTokenInvalid() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        boolean isValid = jwtService.validateRefresh(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testValidateAccessTokenWithRefreshToken() {
        // Given
        long userId = 1L;
        String refreshToken = jwtService.generateRefreshToken(userId);

        // When
        boolean isValid = jwtService.validateAccess(refreshToken);

        // Then
        assertFalse(isValid); // Refresh token should not validate as access token
    }

    @Test
    void testValidateRefreshTokenWithAccessToken() {
        // Given
        long userId = 1L;
        Set<String> roles = Set.of("USER");
        String accessToken = jwtService.generateAccessToken(userId, roles);

        // When
        boolean isValid = jwtService.validateRefresh(accessToken);

        // Then
        assertFalse(isValid); // Access token should not validate as refresh token
    }

    @Test
    void testExtractUserId() {
        // Given
        long userId = 42L;
        Set<String> roles = Set.of("USER");
        String token = jwtService.generateAccessToken(userId, roles);

        // When
        long extractedUserId = jwtService.extractUserId(token);

        // Then
        assertEquals(userId, extractedUserId);
    }

    @Test
    void testExtractUserIdFromRefreshToken() {
        // Given
        long userId = 123L;
        String token = jwtService.generateRefreshToken(userId);

        // When
        long extractedUserId = jwtService.extractUserId(token);

        // Then
        assertEquals(userId, extractedUserId);
    }

    @Test
    void testExtractRoles() {
        // Given
        long userId = 1L;
        Set<String> roles = Set.of("USER", "ADMIN");
        String token = jwtService.generateAccessToken(userId, roles);

        // When
        Set<String> extractedRoles = jwtService.extractRoles(token);

        // Then
        assertEquals(roles, extractedRoles);
    }

    @Test
    void testExtractRolesEmpty() {
        // Given
        long userId = 1L;
        Set<String> roles = Set.of();
        String token = jwtService.generateAccessToken(userId, roles);

        // When
        Set<String> extractedRoles = jwtService.extractRoles(token);

        // Then
        assertTrue(extractedRoles.isEmpty());
    }

    @Test
    void testExtractRolesFromRefreshToken() {
        // Given
        long userId = 1L;
        String refreshToken = jwtService.generateRefreshToken(userId);

        // When
        Set<String> extractedRoles = jwtService.extractRoles(refreshToken);

        // Then
        assertTrue(extractedRoles.isEmpty()); // Refresh tokens don't have roles
    }

    @Test
    void testExtractRolesNull() {
        // Given
        long userId = 1L;
        String token = jwtService.generateAccessToken(userId, null);

        // When
        Set<String> extractedRoles = jwtService.extractRoles(token);

        // Then
        assertTrue(extractedRoles.isEmpty());
    }

    @Test
    void testExtractUserIdInvalidToken() {
        // Given
        String invalidToken = "invalid.token.string";

        // When & Then
        assertThrows(RuntimeException.class, () -> jwtService.extractUserId(invalidToken));
    }

    @Test
    void testExtractRolesInvalidToken() {
        // Given
        String invalidToken = "invalid.token.string";

        // When & Then
        assertThrows(RuntimeException.class, () -> jwtService.extractRoles(invalidToken));
    }

    @Test
    void testValidateAccessTokenMalformed() {
        // Given
        String malformedToken = "not.a.jwt";

        // When
        boolean isValid = jwtService.validateAccess(malformedToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testValidateRefreshTokenMalformed() {
        // Given
        String malformedToken = "not.a.jwt";

        // When
        boolean isValid = jwtService.validateRefresh(malformedToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testTokenTypeEnum() {
        // Test enum values
        assertEquals("ACCESS", JwtService.TokenType.ACCESS.name());
        assertEquals("REFRESH", JwtService.TokenType.REFRESH.name());
    }

    @Test
    void testGenerateRefreshTokenHasJti() {
        // Given
        long userId = 1L;

        // When
        String token1 = jwtService.generateRefreshToken(userId);
        String token2 = jwtService.generateRefreshToken(userId);

        // Then - Each refresh token should have unique JTI
        assertNotEquals(token1, token2);
    }
}