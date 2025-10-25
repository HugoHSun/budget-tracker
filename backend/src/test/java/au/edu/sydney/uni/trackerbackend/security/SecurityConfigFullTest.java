package au.edu.sydney.uni.trackerbackend.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigFullTest {
    @Test
    void testAllBeans() throws Exception {
        CorsProps corsProps = new CorsProps("http://localhost:3000");
        JwtAuthFilter jwtAuthFilter = new JwtAuthFilter(new JwtService(new JwtProps("issuer", "secret", 900, 604800)));
        JpaUserDetailsService userDetailsService = org.mockito.Mockito.mock(JpaUserDetailsService.class);
        SecurityConfig config = new SecurityConfig(corsProps, jwtAuthFilter, userDetailsService);

        // Test passwordEncoder
        PasswordEncoder encoder = config.passwordEncoder();
        assertTrue(encoder.matches("pw", encoder.encode("pw")));

        // Test corsConfigurationSource
        CorsConfigurationSource source = config.corsConfigurationSource();
        assertNotNull(source.getCorsConfiguration(new MockHttpServletRequest()));

        // Test authenticationManager
        AuthenticationManager manager = config.authenticationManager(encoder);
        assertNotNull(manager);

        // Test filterChain (smoke test)
        SecurityFilterChain chain = config.filterChain(org.mockito.Mockito
                .mock(org.springframework.security.config.annotation.web.builders.HttpSecurity.class));
        assertNotNull(chain);
    }
}
