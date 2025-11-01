package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.UserGoalThresholdPolicyRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.security.AuthUser;
import au.edu.sydney.uni.trackerbackend.security.JwtService;
import au.edu.sydney.uni.trackerbackend.security.LoginUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Set;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SimpleAuthControllerUnitTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private UserGoalThresholdPolicyRepository policyRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        // Setup is handled by @Mock and @InjectMocks annotations
    }

    @Test
    void testRegisterSuccess() {
        // Given
        AuthController.RegisterReq request = new AuthController.RegisterReq(
                "test@example.com", "John", "Doe", "Password1!");

        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(1L);
        when(mockUser.getEmail()).thenReturn("test@example.com");
        when(mockUser.getFirstName()).thenReturn("John");
        when(mockUser.getLastName()).thenReturn("Doe");

        when(userRepo.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("hashedPassword");
        when(userRepo.save(any(User.class))).thenReturn(mockUser);

        // When
        ResponseEntity<AuthController.RegisterRes> response = authController.register(request);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        var location = response.getHeaders().getLocation();
        assertNotNull(location);
        assertEquals("/api/auth/me", location.toString());
        var body = response.getBody();
        assertNotNull(body);
        var userRes = body.user();
        assertNotNull(userRes);
        assertEquals("test@example.com", userRes.email());
        assertEquals("John", userRes.firstName());
        assertEquals("Doe", userRes.lastName());
        assertEquals("John Doe", userRes.name());
        verify(userRepo).existsByEmail(request.email());
        verify(passwordEncoder).encode(request.password());
        verify(userRepo).save(any(User.class));
    }

    @Test
    void testRegisterEmailAlreadyExists() {
        // Given
        AuthController.RegisterReq request = new AuthController.RegisterReq(
                "existing@example.com", "Jane", "Smith", "Password1!");
        when(userRepo.existsByEmail(request.email())).thenReturn(true);

        // when or then
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authController.register(request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(userRepo).existsByEmail(request.email());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepo, never()).save(any());
    }

    @Test
    void testLoginSuccess() {
        // Given
        AuthController.LoginReq request = new AuthController.LoginReq(
                "user@example.com", "password123");

        LoginUser mockLoginUser = mock(LoginUser.class);
        when(mockLoginUser.getId()).thenReturn(1L);
        when(mockLoginUser.getRoles()).thenReturn(Set.of("USER"));

        Authentication mockAuth = mock(Authentication.class);
        when(mockAuth.getPrincipal()).thenReturn(mockLoginUser);

        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(1L);
        when(mockUser.getEmail()).thenReturn("user@example.com");
        when(mockUser.getFirstName()).thenReturn("John");
        when(mockUser.getLastName()).thenReturn("Doe");

        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mockAuth);
        when(jwtService.generateAccessToken(1L, Set.of("USER"))).thenReturn("accessToken123");
        when(jwtService.generateRefreshToken(1L)).thenReturn("refreshToken123");
        when(userRepo.findById(1L)).thenReturn(Optional.of(mockUser));

        // When
        ResponseEntity<AuthController.LoginRes> response = authController.login(request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        var loginRes = response.getBody();
        assertNotNull(loginRes);
        assertEquals("accessToken123", loginRes.accessToken());
        var userResLogin = loginRes.user();
        assertNotNull(userResLogin);
        assertEquals("user@example.com", userResLogin.email());
        assertEquals("John", userResLogin.firstName());
        assertEquals("Doe", userResLogin.lastName());
        assertTrue(response.getHeaders().containsKey("Set-Cookie"));
        verify(authManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService).generateAccessToken(1L, Set.of("USER"));
        verify(jwtService).generateRefreshToken(1L);
        verify(userRepo).findById(1L);
    }

    @Test
    void testRefreshSuccess() {
        // Given
        String refreshToken = "validRefreshToken";
        long userId = 1L;

        when(jwtService.validateRefresh(refreshToken)).thenReturn(true);
        when(jwtService.extractUserId(refreshToken)).thenReturn(userId);
        when(jwtService.generateRefreshToken(userId)).thenReturn("newRefreshToken");
        when(jwtService.generateAccessToken(userId, Set.of("USER"))).thenReturn("newAccessToken");

        // When
        ResponseEntity<AuthController.RefreshRes> response = authController.refresh(refreshToken);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        var refreshRes = response.getBody();
        assertNotNull(refreshRes);
        assertEquals("newAccessToken", refreshRes.accessToken());
        assertTrue(response.getHeaders().containsKey("Set-Cookie"));
        verify(jwtService).validateRefresh(refreshToken);
        verify(jwtService).extractUserId(refreshToken);
        verify(jwtService).generateRefreshToken(userId);
        verify(jwtService).generateAccessToken(userId, Set.of("USER"));
    }

    @Test
    void testRefreshInvalidToken() {
        // Given
        String invalidRefreshToken = "invalidToken";
        when(jwtService.validateRefresh(invalidRefreshToken)).thenReturn(false);

        // when or then
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authController.refresh(invalidRefreshToken));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verify(jwtService).validateRefresh(invalidRefreshToken);
        verify(jwtService, never()).extractUserId(any());
    }

    @Test
    void testRefreshNullToken() {
        // when or then
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authController.refresh(null));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verify(jwtService, never()).validateRefresh(any());
    }

    @Test
    void testMeSuccess() {
        // Given
        AuthUser authUser = new AuthUser(1L, Set.of("USER"));
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(1L);
        when(mockUser.getEmail()).thenReturn("user@example.com");
        when(mockUser.getFirstName()).thenReturn("John");
        when(mockUser.getLastName()).thenReturn("Doe");

        when(userRepo.findById(1L)).thenReturn(Optional.of(mockUser));

        // When
        AuthController.UserRes response = authController.me(authUser);

        // Then
        assertEquals(1L, response.id());
        assertEquals("user@example.com", response.email());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals("John Doe", response.name());
        assertEquals(Set.of("USER"), response.roles());
        verify(userRepo).findById(1L);
    }

    @Test
    void testMeUserNotFound() {
        // Given
        AuthUser authUser = new AuthUser(999L, Set.of("USER"));
        when(userRepo.findById(999L)).thenReturn(Optional.empty());

        // when or then
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authController.me(authUser));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(userRepo).findById(999L);
    }

    @Test
    void testRegisterReqRecord() {
        // Given
        String email = "test@example.com";
        String firstName = "John";
        String lastName = "Doe";
        String password = "Password1!";

        // When
        AuthController.RegisterReq request = new AuthController.RegisterReq(email, firstName, lastName, password);

        // Then
        assertEquals(email, request.email());
        assertEquals(firstName, request.firstName());
        assertEquals(lastName, request.lastName());
        assertEquals(password, request.password());
    }

    @Test
    void testLoginReqRecord() {
        // Given
        String email = "user@example.com";
        String password = "Password1!";

        // When
        AuthController.LoginReq request = new AuthController.LoginReq(email, password);

        // Then
        assertEquals(email, request.email());
        assertEquals(password, request.password());
    }

    @Test
    void testUserResRecord() {
        // Given
        Long id = 1L;
        String email = "user@example.com";
        String firstName = "John";
        String lastName = "Doe";
        String name = "John Doe";
        Set<String> roles = Set.of("USER", "ADMIN");

        // When
        AuthController.UserRes userRes = new AuthController.UserRes(id, email, firstName, lastName, name, roles);

        // Then
        assertEquals(id, userRes.id());
        assertEquals(email, userRes.email());
        assertEquals(firstName, userRes.firstName());
        assertEquals(lastName, userRes.lastName());
        assertEquals(name, userRes.name());
        assertEquals(roles, userRes.roles());
    }

    @Test
    void testRegisterResRecord() {
        // Given
        AuthController.UserRes userRes = new AuthController.UserRes(
                1L, "user@example.com", "John", "Doe", "John Doe", Set.of("USER"));

        // When
        AuthController.RegisterRes registerRes = new AuthController.RegisterRes(userRes);

        // Then
        assertEquals(userRes, registerRes.user());
    }

    @Test
    void testLoginResRecord() {
        // Given
        String accessToken = "accessToken123";
        AuthController.UserRes userRes = new AuthController.UserRes(
                1L, "user@example.com", "John", "Doe", "John Doe", Set.of("USER"));

        // When
        AuthController.LoginRes loginRes = new AuthController.LoginRes(accessToken, userRes);

        // Then
        assertEquals(accessToken, loginRes.accessToken());
        assertEquals(userRes, loginRes.user());
    }

    @Test
    void testRefreshResRecord() {
        // Given
        String accessToken = "newAccessToken123";

        // When
        AuthController.RefreshRes refreshRes = new AuthController.RefreshRes(accessToken);

        // Then
        assertEquals(accessToken, refreshRes.accessToken());
    }

    @Test
    void testAuthControllerConstructor() {
        // Given
        UserRepository userRepo = mock(UserRepository.class);
        UserGoalThresholdPolicyRepository policyRepo = mock(UserGoalThresholdPolicyRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        AuthenticationManager authManager = mock(AuthenticationManager.class);
        JwtService jwtService = mock(JwtService.class);

        // When
        AuthController controller = new AuthController(userRepo, policyRepo, passwordEncoder, authManager, jwtService);

        // Then
        assertNotNull(controller);
    }

    @Test
    void testRegisterWithDifferentEmailFormats() {
        // Test individual email separately to avoid stubbing conflicts
        String email = "user.name@domain.co.uk";
        reset(userRepo, passwordEncoder, policyRepo);

        AuthController.RegisterReq request = new AuthController.RegisterReq(
                email, "John", "Doe", "Password1!");

        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(2L);
        when(mockUser.getEmail()).thenReturn(email);
        when(mockUser.getFirstName()).thenReturn("John");
        when(mockUser.getLastName()).thenReturn("Doe");

        when(userRepo.existsByEmail(email)).thenReturn(false);
        when(passwordEncoder.encode("Password1!")).thenReturn("hashedPassword");
        when(userRepo.save(any(User.class))).thenReturn(mockUser);

        ResponseEntity<AuthController.RegisterRes> response = authController.register(request);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        var body = response.getBody();
        assertNotNull(body);
        assertNotNull(body.user());
        assertEquals(email, body.user().email());
    }

    @Test
    void testRegisterWithDifferentNames() {
        // Test individual name separately
        String[] name = { "Jane", "Smith" };
        reset(userRepo, passwordEncoder, policyRepo);

        AuthController.RegisterReq request = new AuthController.RegisterReq(
                "jane@example.com", name[0], name[1], "Password1!");

        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(3L);
        when(mockUser.getEmail()).thenReturn("jane@example.com");
        when(mockUser.getFirstName()).thenReturn(name[0]);
        when(mockUser.getLastName()).thenReturn(name[1]);

        when(userRepo.existsByEmail("jane@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password1!")).thenReturn("hashedPassword");
        when(userRepo.save(any(User.class))).thenReturn(mockUser);

        ResponseEntity<AuthController.RegisterRes> response = authController.register(request);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        var body = response.getBody();
        assertNotNull(body);
        var userRes = body.user();
        assertNotNull(userRes);
        assertEquals(name[0], userRes.firstName());
        assertEquals(name[1], userRes.lastName());
        assertEquals(name[0] + " " + name[1], userRes.name());
    }

    @Test
    void testMeWithDifferentRoles() {
        // Given
        var roleSets = List.of(Set.of("USER"), Set.of("ADMIN"), Set.of("USER", "ADMIN"));

        for (Set<String> roles : roleSets) {
            AuthUser authUser = new AuthUser(1L, roles);
            User mockUser = mock(User.class);
            when(mockUser.getId()).thenReturn(1L);
            when(mockUser.getEmail()).thenReturn("user@example.com");
            when(mockUser.getFirstName()).thenReturn("John");
            when(mockUser.getLastName()).thenReturn("Doe");

            when(userRepo.findById(1L)).thenReturn(Optional.of(mockUser));

            // When
            AuthController.UserRes response = authController.me(authUser);

            // Then
            assertEquals(roles, response.roles());
        }
    }

    @Test
    void testUserResWithDifferentRoleCombinations() {
        // Test various role combinations
        var roleCombinations = List.of(
                Set.of("USER"),
                Set.of("ADMIN"),
                Set.of("USER", "ADMIN"),
                Set.of("MODERATOR"),
                Set.of("USER", "MODERATOR", "ADMIN"));

        for (Set<String> roles : roleCombinations) {
            // When
            AuthController.UserRes userRes = new AuthController.UserRes(
                    1L, "user@example.com", "John", "Doe", "John Doe", roles);

            // Then
            assertEquals(roles, userRes.roles());
            assertEquals(roles.size(), userRes.roles().size());
        }
    }
}
