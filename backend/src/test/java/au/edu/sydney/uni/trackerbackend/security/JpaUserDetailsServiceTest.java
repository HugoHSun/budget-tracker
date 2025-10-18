package au.edu.sydney.uni.trackerbackend.security;

import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JpaUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JpaUserDetailsService jpaUserDetailsService;

    @Test
    void testLoadUserByUsernameSuccess() {
        // Given
        String email = "test@example.com";
        User testUser = mock(User.class);
        when(testUser.getId()).thenReturn(1L);
        when(testUser.getEmail()).thenReturn(email);
        when(testUser.getPasswordHash()).thenReturn("hashedPassword123");
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // When
        UserDetails userDetails = jpaUserDetailsService.loadUserByUsername(email);

        // Then
        assertNotNull(userDetails);
        assertInstanceOf(LoginUser.class, userDetails);

        LoginUser loginUser = (LoginUser) userDetails;
        assertEquals(1L, loginUser.getId());
        assertEquals(email, loginUser.getUsername());
        assertEquals("hashedPassword123", loginUser.getPassword());

        // Check authorities
        assertNotNull(loginUser.getAuthorities());
        assertEquals(1, loginUser.getAuthorities().size());
        assertTrue(loginUser.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_USER".equals(auth.getAuthority())));
    }

    @Test
    void testLoadUserByUsernameNotFound() {
        // Given
        String email = "nonexistent@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // When & Then
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class,
                () -> jpaUserDetailsService.loadUserByUsername(email));

        assertEquals("User not found: " + email, exception.getMessage());
        verify(userRepository).findByEmail(email);
    }

    @Test
    void testLoadUserByUsernameWithDifferentEmail() {
        // Given
        String email1 = "user1@example.com";
        String email2 = "user2@example.com";

        User user1 = mock(User.class);
        when(user1.getId()).thenReturn(1L);
        when(user1.getEmail()).thenReturn(email1);
        when(user1.getPasswordHash()).thenReturn("hash1");

        User user2 = mock(User.class);
        when(user2.getId()).thenReturn(2L);
        when(user2.getEmail()).thenReturn(email2);
        when(user2.getPasswordHash()).thenReturn("hash2");

        // When & Then - Test each separately to avoid unnecessary stubbing
        when(userRepository.findByEmail(email1)).thenReturn(Optional.of(user1));
        UserDetails userDetails1 = jpaUserDetailsService.loadUserByUsername(email1);
        assertEquals(email1, userDetails1.getUsername());
        assertEquals(1L, ((LoginUser) userDetails1).getId());

        // Reset and test second user
        reset(userRepository);
        when(userRepository.findByEmail(email2)).thenReturn(Optional.of(user2));
        UserDetails userDetails2 = jpaUserDetailsService.loadUserByUsername(email2);
        assertEquals(email2, userDetails2.getUsername());
        assertEquals(2L, ((LoginUser) userDetails2).getId());
    }

    @Test
    void testUserDetailsProperties() {
        // Given
        String email = "test@example.com";
        User testUser = mock(User.class);
        when(testUser.getId()).thenReturn(1L);
        when(testUser.getEmail()).thenReturn(email);
        when(testUser.getPasswordHash()).thenReturn("hashedPassword123");
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // When
        UserDetails userDetails = jpaUserDetailsService.loadUserByUsername(email);

        // Then
        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());
        assertTrue(userDetails.isEnabled());
    }
}