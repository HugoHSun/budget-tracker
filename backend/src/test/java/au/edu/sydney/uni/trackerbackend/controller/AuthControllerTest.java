package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.controller.AuthController.*;
import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.security.AuthUser;
import au.edu.sydney.uni.trackerbackend.security.JwtService;
import au.edu.sydney.uni.trackerbackend.security.LoginUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@TestPropertySource(properties = {
                "backend.auth.refresh-cookie.secure=false"
})
class AuthControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private UserRepository userRepository;

        @MockitoBean
        private PasswordEncoder passwordEncoder;

        @MockitoBean
        private AuthenticationManager authenticationManager;

        @MockitoBean
        private JwtService jwtService;

        private User testUser;
        private LoginUser loginUser;

        @BeforeEach
        void setUp() {
                testUser = new User();
                testUser.setEmail("test@example.com");
                testUser.setFirstName("John");
                testUser.setLastName("Doe");
                testUser.setPasswordHash("hashedPassword");

                // Use reflection to set ID since there's no setter
                try {
                        var field = testUser.getClass().getSuperclass().getDeclaredField("id");
                        field.setAccessible(true);
                        field.set(testUser, 1L);
                } catch (Exception e) {
                        // Handle reflection error
                }

                Collection<GrantedAuthority> authorities = Set.of(new SimpleGrantedAuthority("ROLE_USER"));
                loginUser = new LoginUser(1L, "test@example.com", "hashedPassword", authorities);
        }

        @Test
        void testRegisterSuccess() throws Exception {
                // Given
                RegisterReq registerReq = new RegisterReq(
                                "newuser@example.com",
                                "John",
                                "Doe",
                                "password123");

                User newUser = new User();
                newUser.setEmail("newuser@example.com");
                newUser.setFirstName("John");
                newUser.setLastName("Doe");
                newUser.setPasswordHash("hashedPassword");

                // Set ID via reflection
                try {
                        var field = newUser.getClass().getSuperclass().getDeclaredField("id");
                        field.setAccessible(true);
                        field.set(newUser, 2L);
                } catch (Exception e) {
                        // Handle reflection error
                }

                when(userRepository.existsByEmail(anyString())).thenReturn(false);
                when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
                when(userRepository.save(any(User.class))).thenReturn(newUser);

                // when and then
                mockMvc.perform(post("/api/auth/register")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(registerReq)))
                                .andExpect(status().isCreated())
                                .andExpect(header().string("Location", "/api/auth/me"))
                                .andExpect(jsonPath("$.user.email").value("newuser@example.com"))
                                .andExpect(jsonPath("$.user.firstName").value("John"))
                                .andExpect(jsonPath("$.user.lastName").value("Doe"))
                                .andExpect(jsonPath("$.user.name").value("John Doe"));

                verify(userRepository).existsByEmail("newuser@example.com");
                verify(passwordEncoder).encode("password123");
                verify(userRepository).save(any(User.class));
        }

        @Test
        void testRegisterEmailAlreadyExists() throws Exception {
                // Given
                RegisterReq registerReq = new RegisterReq(
                                "existing@example.com",
                                "John",
                                "Doe",
                                "password123");

                when(userRepository.existsByEmail(anyString())).thenReturn(true);

                // when and then
                mockMvc.perform(post("/api/auth/register")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(registerReq)))
                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.code").value("CONFLICT"))
                                .andExpect(jsonPath("$.message").value("Email already registered"));

                verify(userRepository).existsByEmail("existing@example.com");
                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void testRegisterValidationError() throws Exception {
                // Given - invalid email and short password
                RegisterReq registerReq = new RegisterReq(
                                "invalid-email",
                                "",
                                "Doe",
                                "123");

                // when and then
                mockMvc.perform(post("/api/auth/register")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(registerReq)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

                verify(userRepository, never()).existsByEmail(anyString());
                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void testLoginSuccess() throws Exception {
                // Given
                LoginReq loginReq = new LoginReq("test@example.com", "password123");

                Authentication authentication = mock(Authentication.class);
                when(authentication.getPrincipal()).thenReturn(loginUser);

                when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenReturn(authentication);
                when(jwtService.generateAccessToken(anyLong(), anySet())).thenReturn("access-token");
                when(jwtService.generateRefreshToken(anyLong())).thenReturn("refresh-token");
                when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

                // when and then
                mockMvc.perform(post("/api/auth/login")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginReq)))
                                .andExpect(status().isOk())
                                .andExpect(header().exists("Set-Cookie"))
                                .andExpect(jsonPath("$.accessToken").value("access-token"))
                                .andExpect(jsonPath("$.user.email").value("test@example.com"))
                                .andExpect(jsonPath("$.user.firstName").value("John"))
                                .andExpect(jsonPath("$.user.lastName").value("Doe"))
                                .andExpect(jsonPath("$.user.name").value("John Doe"));

                verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
                verify(jwtService).generateAccessToken(1L, Set.of("USER"));
                verify(jwtService).generateRefreshToken(1L);
                verify(userRepository).findById(1L);
        }

        @Test
        void testLoginInvalidCredentials() throws Exception {
                // Given
                LoginReq loginReq = new LoginReq("test@example.com", "wrongpassword");

                when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenThrow(new BadCredentialsException("Bad credentials"));

                // when and then
                mockMvc.perform(post("/api/auth/login")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginReq)))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                                .andExpect(jsonPath("$.message").value("Email or password is incorrect"));

                verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
                verify(jwtService, never()).generateAccessToken(anyLong(), anySet());
                verify(userRepository, never()).findById(anyLong());
        }

        @Test
        void testLoginUserNotFoundAfterAuth() throws Exception {
                // Given
                LoginReq loginReq = new LoginReq("test@example.com", "password123");

                Authentication authentication = mock(Authentication.class);
                when(authentication.getPrincipal()).thenReturn(loginUser);

                when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenReturn(authentication);
                when(jwtService.generateAccessToken(anyLong(), anySet())).thenReturn("access-token");
                when(jwtService.generateRefreshToken(anyLong())).thenReturn("refresh-token");
                when(userRepository.findById(1L)).thenReturn(Optional.empty());

                // when and then
                mockMvc.perform(post("/api/auth/login")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginReq)))
                                .andExpect(status().isUnauthorized());

                verify(userRepository).findById(1L);
        }

        @Test
        void testRefreshTokenSuccess() throws Exception {
                // Given
                String refreshToken = "valid-refresh-token";
                when(jwtService.validateRefresh(refreshToken)).thenReturn(true);
                when(jwtService.extractUserId(refreshToken)).thenReturn(1L);
                when(jwtService.generateRefreshToken(1L)).thenReturn("new-refresh-token");
                when(jwtService.generateAccessToken(1L, Set.of("USER"))).thenReturn("new-access-token");

                // when and then
                mockMvc.perform(post("/api/auth/refresh")
                                .with(csrf())
                                .cookie(new jakarta.servlet.http.Cookie("rt", refreshToken)))
                                .andExpect(status().isOk())
                                .andExpect(header().exists("Set-Cookie"))
                                .andExpect(jsonPath("$.accessToken").value("new-access-token"));

                verify(jwtService).validateRefresh(refreshToken);
                verify(jwtService).extractUserId(refreshToken);
                verify(jwtService).generateRefreshToken(1L);
                verify(jwtService).generateAccessToken(1L, Set.of("USER"));
        }

        @Test
        void testRefreshTokenMissing() throws Exception {
                // when and then
                mockMvc.perform(post("/api/auth/refresh")
                                .with(csrf()))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.code").value("TOKEN_INVALID_OR_EXPIRED"))
                                .andExpect(jsonPath("$.message").value("Refresh token invalid or expired"));

                verify(jwtService, never()).validateRefresh(anyString());
        }

        @Test
        void testRefreshTokenInvalid() throws Exception {
                // Given
                String invalidToken = "invalid-refresh-token";
                when(jwtService.validateRefresh(invalidToken)).thenReturn(false);

                // when and then
                mockMvc.perform(post("/api/auth/refresh")
                                .with(csrf())
                                .cookie(new jakarta.servlet.http.Cookie("rt", invalidToken)))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.code").value("TOKEN_INVALID_OR_EXPIRED"))
                                .andExpect(jsonPath("$.message").value("Refresh token invalid or expired"));

                verify(jwtService).validateRefresh(invalidToken);
                verify(jwtService, never()).extractUserId(anyString());
        }

        @Test
        @WithMockUser
        void testGetMeSuccess() throws Exception {
                // Given
                AuthUser authUser = new AuthUser(1L, Set.of("USER"));
                when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

                // when and then
                mockMvc.perform(get("/api/auth/me")
                                .with(authentication(new UsernamePasswordAuthenticationToken(authUser, null,
                                                Set.of(new SimpleGrantedAuthority("ROLE_USER"))))))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.email").value("test@example.com"))
                                .andExpect(jsonPath("$.firstName").value("John"))
                                .andExpect(jsonPath("$.lastName").value("Doe"))
                                .andExpect(jsonPath("$.name").value("John Doe"))
                                .andExpect(jsonPath("$.roles[0]").value("USER"));

                verify(userRepository).findById(1L);
        }

        @Test
        @WithMockUser
        void testGetMeUserNotFound() throws Exception {
                // Given
                AuthUser authUser = new AuthUser(999L, Set.of("USER"));
                when(userRepository.findById(999L)).thenReturn(Optional.empty());

                // when and then
                mockMvc.perform(get("/api/auth/me")
                                .with(authentication(new UsernamePasswordAuthenticationToken(authUser, null,
                                                Set.of(new SimpleGrantedAuthority("ROLE_USER"))))))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

                verify(userRepository).findById(999L);
        }

        @Test
        void testLoginValidationError() throws Exception {
                // Given - invalid login request
                LoginReq loginReq = new LoginReq("", ""); // empty field stuff

                // when and then
                mockMvc.perform(post("/api/auth/login")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginReq)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

                verify(authenticationManager, never()).authenticate(any());
        }

        @Test
        void testRegisterMalformedJson() throws Exception {
                // when and then
                mockMvc.perform(post("/api/auth/register")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{invalid json"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"));

                verify(userRepository, never()).existsByEmail(anyString());
        }

        @Test
        void testGetMeWithoutAuthentication() throws Exception {
                // when and then
                mockMvc.perform(get("/api/auth/me"))
                                .andExpect(status().isUnauthorized());

                verify(userRepository, never()).findById(anyLong());
        }

}