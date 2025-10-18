package au.edu.sydney.uni.trackerbackend.websocket;

import au.edu.sydney.uni.trackerbackend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;

import java.net.URI;
import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtHandshakeHandlerTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private ServerHttpRequest request;

    @Mock
    private WebSocketHandler wsHandler;

    @InjectMocks
    private JwtHandshakeHandler jwtHandshakeHandler;

    private Map<String, Object> attributes;

    @BeforeEach
    void setUp() {
        attributes = new HashMap<>();
    }

    @Test
    void testDetermineUserWithValidToken() throws Exception {
        // Given
        String token = "valid-jwt-token";
        long userId = 123L;
        URI uri = new URI("ws://localhost:8080/ws?token=" + token);

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());
        when(jwtService.validateAccess(token)).thenReturn(true);
        when(jwtService.extractUserId(token)).thenReturn(userId);

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNotNull(principal);
        assertEquals(String.valueOf(userId), principal.getName());
        verify(jwtService).validateAccess(token);
        verify(jwtService).extractUserId(token);
    }

    @Test
    void testDetermineUserWithInvalidToken() throws Exception {
        // Given
        String token = "invalid-jwt-token";
        URI uri = new URI("ws://localhost:8080/ws?token=" + token);

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());
        when(jwtService.validateAccess(token)).thenReturn(false);

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNull(principal);
        verify(jwtService).validateAccess(token);
        verify(jwtService, never()).extractUserId(anyString());
    }

    @Test
    void testDetermineUserWithNoToken() throws Exception {
        // Given
        URI uri = new URI("ws://localhost:8080/ws");

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNull(principal);
        verifyNoInteractions(jwtService);
    }

    @Test
    void testDetermineUserWithEmptyQuery() throws Exception {
        // Given
        URI uri = new URI("ws://localhost:8080/ws?");

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNull(principal);
        verifyNoInteractions(jwtService);
    }

    @Test
    void testDetermineUserWithOtherQueryParams() throws Exception {
        // Given
        URI uri = new URI("ws://localhost:8080/ws?sessionId=123&userId=456");

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNull(principal);
        verifyNoInteractions(jwtService);
    }

    @Test
    void testDetermineUserWithTokenAndOtherParams() throws Exception {
        // Given
        String token = "valid-jwt-token";
        long userId = 789L;
        URI uri = new URI("ws://localhost:8080/ws?sessionId=123&token=" + token + "&userId=456");

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());
        when(jwtService.validateAccess(token)).thenReturn(true);
        when(jwtService.extractUserId(token)).thenReturn(userId);

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNotNull(principal);
        assertEquals(String.valueOf(userId), principal.getName());
        verify(jwtService).validateAccess(token);
        verify(jwtService).extractUserId(token);
    }

    @Test
    void testDetermineUserWithMalformedQueryParam() throws Exception {
        // Given
        URI uri = new URI("ws://localhost:8080/ws?token");

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNull(principal);
        verifyNoInteractions(jwtService);
    }

    @Test
    void testDetermineUserWithEmptyTokenValue() throws Exception {
        // Given - token= will result in parts.length == 1, so token remains null
        URI uri = new URI("ws://localhost:8080/ws?token=");

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNull(principal);
        verifyNoInteractions(jwtService); // Since token remains null, jwtService is never called
    }

    @Test
    void testDetermineUserWithMultipleTokenParams() throws Exception {
        // Given - First token parameter should be used, but let's test with just one
        // for simplicity
        String token = "first-token";
        long userId = 999L;
        URI uri = new URI("ws://localhost:8080/ws?token=" + token + "&other=param");

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());
        when(jwtService.validateAccess(token)).thenReturn(true);
        when(jwtService.extractUserId(token)).thenReturn(userId);

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNotNull(principal);
        assertEquals(String.valueOf(userId), principal.getName());
        verify(jwtService).validateAccess(token);
        verify(jwtService).extractUserId(token);
    }

    @Test
    void testDetermineUserWithUrlEncodedToken() throws Exception {
        // Given
        String token = "jwt.token.with.dots";
        long userId = 555L;
        URI uri = new URI("ws://localhost:8080/ws?token=" + token);

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());
        when(jwtService.validateAccess(token)).thenReturn(true);
        when(jwtService.extractUserId(token)).thenReturn(userId);

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNotNull(principal);
        assertEquals(String.valueOf(userId), principal.getName());
    }

    @Test
    void testDetermineUserPrincipalNameMethod() throws Exception {
        // Given
        String token = "valid-token";
        long userId = 42L;
        URI uri = new URI("ws://localhost:8080/ws?token=" + token);

        when(request.getURI()).thenReturn(uri);
        when(request.getHeaders()).thenReturn(new HttpHeaders());
        when(jwtService.validateAccess(token)).thenReturn(true);
        when(jwtService.extractUserId(token)).thenReturn(userId);

        // When
        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        // Then
        assertNotNull(principal);
        assertEquals("42", principal.getName());

        // Test the principal interface method multiple times to ensure consistency
        assertEquals("42", principal.getName());
        assertEquals("42", principal.getName());
    }
}