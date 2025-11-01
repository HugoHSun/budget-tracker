package au.edu.sydney.uni.trackerbackend.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@SpringJUnitConfig(SecurityConfigFullTest.TestConfig.class)
class SecurityConfigFullTest {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CorsConfigurationSource corsConfigurationSource;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @Test
    void testAllBeans() {
        String raw = "pw";
        assertTrue(passwordEncoder.matches(raw, passwordEncoder.encode(raw)));

        CorsConfiguration corsConfig = corsConfigurationSource.getCorsConfiguration(new MockHttpServletRequest());
        assertNotNull(corsConfig);
        var allowedOrigins = corsConfig.getAllowedOrigins();
        assertNotNull(allowedOrigins);
        assertEquals(1, allowedOrigins.size());
        assertTrue(allowedOrigins.contains("http://localhost:3000"));

        assertNotNull(authenticationManager);
        assertNotNull(securityFilterChain);
    }

    @Configuration
    @Import(SecurityConfig.class)
    static class TestConfig {
        @Bean
        CorsProps corsProps() {
            return new CorsProps("http://localhost:3000");
        }

        @Bean
        @Primary
        JwtProps jwtProps() {
            return new JwtProps(
                "issuer",
                "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789",
                900,
                604800
            );
        }

        @Bean
        JwtService jwtService(JwtProps props) {
            return new JwtService(props);
        }

        @Bean
        JwtAuthFilter jwtAuthFilter(JwtService jwtService) {
            return new JwtAuthFilter(jwtService);
        }

        @Bean
        JpaUserDetailsService jpaUserDetailsService() {
            return mock(JpaUserDetailsService.class);
        }
    }
}
