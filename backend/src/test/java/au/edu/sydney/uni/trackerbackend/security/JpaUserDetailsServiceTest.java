package au.edu.sydney.uni.trackerbackend.security;

import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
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

    private User testUser;

    @BeforeEach
    void setUp() {
        // Create a mock user with ID
        testUser = mock(User.class);
        when(testUser.getId()).thenReturn(1L);
        when(testUser.getEmail()).thenReturn("test@example.com");
        when(testUser.getPasswordHash()).thenReturn("hashedPassword123");
    }

    @Test
    void testLoadUserByUsernameSuccess() {
        // Given
        String email = "test@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // When
        UserDetails userDetails = jpaUserDetailsService.loadUserByUsername(email);

        // Then
        assertNotNull(userDetails);
        assertInstanceOf(LoginUser.class, userDetails);

        LoginUser loginUser = (LoginUser) userDetails;
        assertEquals(testUser.getId(), loginUser.getId());
        assertEquals(testUser.getEmail(), loginUser.getUsername());
        assertEquals(testUser.getPasswordHash(), loginUser.getPassword());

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

        // when and then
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

        when(userRepository.findByEmail(email1)).thenReturn(Optional.of(user1));
        when(userRepository.findByEmail(email2)).thenReturn(Optional.of(user2));

        // When
        UserDetails userDetails1 = jpaUserDetailsService.loadUserByUsername(email1);
        UserDetails userDetails2 = jpaUserDetailsService.loadUserByUsername(email2);

        // Then
        assertNotEquals(((LoginUser) userDetails1).getId(), ((LoginUser) userDetails2).getId());
        assertEquals(email1, userDetails1.getUsername());
        assertEquals(email2, userDetails2.getUsername());
    }

    @Test
    void testUserDetailsProperties() {
        // Given
        String email = "test@example.com";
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