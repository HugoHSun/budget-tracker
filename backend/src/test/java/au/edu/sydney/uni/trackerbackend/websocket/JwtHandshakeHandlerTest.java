package au.edu.sydney.uni.trackerbackend.websocket;

import au.edu.sydney.uni.trackerbackend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
        String token = "valid-jwt-token";
        long userId = 123L;
        when(request.getURI()).thenReturn(new URI("ws://localhost:8080/ws?token=" + token));
        when(jwtService.validateAccess(token)).thenReturn(true);
        when(jwtService.extractUserId(token)).thenReturn(userId);

        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        assertNotNull(principal);
        assertEquals(String.valueOf(userId), principal.getName());
        verify(jwtService).validateAccess(token);
        verify(jwtService).extractUserId(token);
    }

    @Test
    void testDetermineUserWithNoToken() throws Exception {
        when(request.getURI()).thenReturn(new URI("ws://localhost:8080/ws"));

        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        assertNull(principal);
        verifyNoInteractions(jwtService);
    }

    @Test
    void testDetermineUserWithEmptyTokenValue() throws Exception {
        when(request.getURI()).thenReturn(new URI("ws://localhost:8080/ws?token="));

        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        assertNull(principal);
        verifyNoInteractions(jwtService);
    }

    @Test
    void testDetermineUserWithUrlEncodedToken() throws Exception {
        String token = "jwt.token.with.dots";
        long userId = 555L;
        when(request.getURI()).thenReturn(new URI("ws://localhost:8080/ws?token=" + token));
        when(jwtService.validateAccess(token)).thenReturn(true);
        when(jwtService.extractUserId(token)).thenReturn(userId);

        Principal principal = jwtHandshakeHandler.determineUser(request, wsHandler, attributes);

        assertNotNull(principal);
        assertEquals(String.valueOf(userId), principal.getName());
        verify(jwtService).validateAccess(token);
        verify(jwtService).extractUserId(token);
    }
}
