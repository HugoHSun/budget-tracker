package au.edu.sydney.uni.trackerbackend.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock
    private CorsProps corsProps;

    @Mock
    private JwtAuthFilter jwtAuthFilter;

    @Mock
    private JpaUserDetailsService userDetailsService;

    @InjectMocks
    private SecurityConfig securityConfig;

    @Test
    void testPasswordEncoder() {
        // When
        PasswordEncoder passwordEncoder = securityConfig.passwordEncoder();

        // Then
        assertNotNull(passwordEncoder);
        assertInstanceOf(BCryptPasswordEncoder.class, passwordEncoder);
    }

    @Test
    void testAuthenticationManager() {
        // Given
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        // When
        AuthenticationManager authManager = securityConfig.authenticationManager(passwordEncoder);

        // Then
        assertNotNull(authManager);
        assertInstanceOf(ProviderManager.class, authManager);
    }

    @Test
    void testCorsConfigurationSource() {
        // Given
        when(corsProps.allowedOrigins()).thenReturn("http://localhost:3000,http://localhost:8080");

        // When
        CorsConfigurationSource corsSource = securityConfig.corsConfigurationSource();

        // Then
        assertNotNull(corsSource);
        assertInstanceOf(UrlBasedCorsConfigurationSource.class, corsSource);
    }

    @Test
    void testCorsConfigurationSourceSingleOrigin() {
        // Given
        when(corsProps.allowedOrigins()).thenReturn("http://localhost:3000");

        // When
        CorsConfigurationSource corsSource = securityConfig.corsConfigurationSource();

        // Then
        assertNotNull(corsSource);
        assertInstanceOf(UrlBasedCorsConfigurationSource.class, corsSource);
    }

    @Test
    void testCorsConfigurationSourceEmptyOrigins() {
        // Given
        when(corsProps.allowedOrigins()).thenReturn("");

        // When
        CorsConfigurationSource corsSource = securityConfig.corsConfigurationSource();

        // Then
        assertNotNull(corsSource);
        assertInstanceOf(UrlBasedCorsConfigurationSource.class, corsSource);
    }

    @Test
    void testPasswordEncoderFunctionality() {
        // Given
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        String rawPassword = "testPassword123";

        // When
        String encoded = encoder.encode(rawPassword);

        // Then
        assertNotEquals(rawPassword, encoded);
        assertTrue(encoder.matches(rawPassword, encoded));
        assertFalse(encoder.matches("wrongPassword", encoded));
    }

    @Test
    void testBCryptPasswordEncoderConsistency() {
        // Given
        PasswordEncoder encoder1 = securityConfig.passwordEncoder();
        PasswordEncoder encoder2 = securityConfig.passwordEncoder();
        String password = "samePassword";

        // When
        String hash1 = encoder1.encode(password);
        String hash2 = encoder2.encode(password);

        // Then
        assertNotEquals(hash1, hash2); // BCrypt uses salt, so each hash is different
        assertTrue(encoder1.matches(password, hash1));
        assertTrue(encoder1.matches(password, hash2)); // But both should validate the same password
        assertTrue(encoder2.matches(password, hash1));
        assertTrue(encoder2.matches(password, hash2));
    }
}