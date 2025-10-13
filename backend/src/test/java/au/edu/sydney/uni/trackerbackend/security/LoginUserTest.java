package au.edu.sydney.uni.trackerbackend.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LoginUserTest {

    @Test
    void testLoginUserConstructorAndGetters() {
        // Given
        Long id = 1L;
        String email = "test@example.com";
        String passwordHash = "hashedPassword123";
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ROLE_ADMIN"));

        // When
        LoginUser loginUser = new LoginUser(id, email, passwordHash, authorities);

        // Then
        assertEquals(id, loginUser.getId());
        assertEquals(email, loginUser.getUsername());
        assertEquals(passwordHash, loginUser.getPassword());
        assertEquals(authorities, loginUser.getAuthorities());
    }

    @Test
    void testUserDetailsInterfaceMethods() {
        // Given
        LoginUser loginUser = new LoginUser(1L, "test@example.com", "hash", List.of());

        // Then
        assertTrue(loginUser.isAccountNonExpired());
        assertTrue(loginUser.isAccountNonLocked());
        assertTrue(loginUser.isCredentialsNonExpired());
        assertTrue(loginUser.isEnabled());
    }

    @Test
    void testGetRoles() {
        // Given
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ROLE_ADMIN"));
        LoginUser loginUser = new LoginUser(1L, "test@example.com", "hash", authorities);

        // When
        Set<String> roles = loginUser.getRoles();

        // Then
        assertEquals(Set.of("USER", "ADMIN"), roles);
    }

    @Test
    void testGetRolesWithoutRolePrefix() {
        // Given
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("USER"),
                new SimpleGrantedAuthority("ADMIN"));
        LoginUser loginUser = new LoginUser(1L, "test@example.com", "hash", authorities);

        // When
        Set<String> roles = loginUser.getRoles();

        // Then
        assertEquals(Set.of("USER", "ADMIN"), roles);
    }

    @Test
    void testGetRolesEmpty() {
        // Given
        LoginUser loginUser = new LoginUser(1L, "test@example.com", "hash", List.of());

        // When
        Set<String> roles = loginUser.getRoles();

        // Then
        assertTrue(roles.isEmpty());
    }

    @Test
    void testGetRolesMixed() {
        // Given
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ADMIN"),
                new SimpleGrantedAuthority("ROLE_MODERATOR"));
        LoginUser loginUser = new LoginUser(1L, "test@example.com", "hash", authorities);

        // When
        Set<String> roles = loginUser.getRoles();

        // Then
        assertEquals(Set.of("USER", "ADMIN", "MODERATOR"), roles);
    }
}