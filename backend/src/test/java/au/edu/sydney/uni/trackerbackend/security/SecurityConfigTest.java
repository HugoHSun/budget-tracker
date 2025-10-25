package au.edu.sydney.uni.trackerbackend.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityConfigTest {
    private CorsProps corsProps;
    private JwtAuthFilter jwtAuthFilter;
    private JpaUserDetailsService userDetailsService;
    private SecurityConfig config;

    @BeforeEach
    void setUp() {
        corsProps = new CorsProps("http://localhost:3000");
        jwtAuthFilter = mock(JwtAuthFilter.class);
        userDetailsService = mock(JpaUserDetailsService.class);
        config = new SecurityConfig(corsProps, jwtAuthFilter, userDetailsService);
    }

    @Test
    void testPasswordEncoderBean() {
        assertNotNull(config.passwordEncoder());
        assertTrue(config.passwordEncoder().matches("password", config.passwordEncoder().encode("password")));
    }

    @Test
    void testCorsConfigurationSourceBean() {
        CorsConfigurationSource source = config.corsConfigurationSource();
        assertNotNull(source);
    }

    @Test
    void testAuthenticationManagerBean() {
        PasswordEncoder encoder = config.passwordEncoder();
        AuthenticationManager manager = config.authenticationManager(encoder);
        assertNotNull(manager);
    }
}
