package au.edu.sydney.uni.trackerbackend.websocket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.StompWebSocketEndpointRegistration;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebSocketConfigTest {

    @Mock
    private JwtHandshakeHandler jwtHandshakeHandler;

    @Mock
    private MessageBrokerRegistry messageBrokerRegistry;

    @Mock
    private StompEndpointRegistry stompEndpointRegistry;

    @Mock
    private StompWebSocketEndpointRegistration endpointRegistration;

    @InjectMocks
    private WebSocketConfig webSocketConfig;

    @BeforeEach
    void setUp() {
        // Reset mocks before each test
        reset(jwtHandshakeHandler, messageBrokerRegistry, stompEndpointRegistry, endpointRegistration);
    }

    @Test
    void testConfigureMessageBroker() {
        // When
        webSocketConfig.configureMessageBroker(messageBrokerRegistry);

        // Then
        verify(messageBrokerRegistry).enableSimpleBroker("/topic", "/queue");
        verify(messageBrokerRegistry).setApplicationDestinationPrefixes("/app");
        verify(messageBrokerRegistry).setUserDestinationPrefix("/user");
    }

    @Test
    void testRegisterStompEndpoints() {
        // Given
        when(stompEndpointRegistry.addEndpoint("/ws")).thenReturn(endpointRegistration);
        when(endpointRegistration.setHandshakeHandler(jwtHandshakeHandler)).thenReturn(endpointRegistration);
        when(endpointRegistration.setAllowedOriginPatterns("*")).thenReturn(endpointRegistration);

        // When
        webSocketConfig.registerStompEndpoints(stompEndpointRegistry);

        // Then
        verify(stompEndpointRegistry).addEndpoint("/ws");
        verify(endpointRegistration).setHandshakeHandler(jwtHandshakeHandler);
        verify(endpointRegistration).setAllowedOriginPatterns("*");
    }

    @Test
    void testConfigureMessageBrokerWithMultipleCalls() {
        // When - Call multiple times to ensure idempotency
        webSocketConfig.configureMessageBroker(messageBrokerRegistry);
        webSocketConfig.configureMessageBroker(messageBrokerRegistry);

        // Then
        verify(messageBrokerRegistry, times(2)).enableSimpleBroker("/topic", "/queue");
        verify(messageBrokerRegistry, times(2)).setApplicationDestinationPrefixes("/app");
        verify(messageBrokerRegistry, times(2)).setUserDestinationPrefix("/user");
    }

    @Test
    void testRegisterStompEndpointsWithMultipleCalls() {
        // Given
        when(stompEndpointRegistry.addEndpoint("/ws")).thenReturn(endpointRegistration);
        when(endpointRegistration.setHandshakeHandler(jwtHandshakeHandler)).thenReturn(endpointRegistration);
        when(endpointRegistration.setAllowedOriginPatterns("*")).thenReturn(endpointRegistration);

        // When - Call multiple times to ensure idempotency
        webSocketConfig.registerStompEndpoints(stompEndpointRegistry);
        webSocketConfig.registerStompEndpoints(stompEndpointRegistry);

        // Then
        verify(stompEndpointRegistry, times(2)).addEndpoint("/ws");
        verify(endpointRegistration, times(2)).setHandshakeHandler(jwtHandshakeHandler);
        verify(endpointRegistration, times(2)).setAllowedOriginPatterns("*");
    }

    @Test
    void testWebSocketConfigConstructor() {
        // Given
        JwtHandshakeHandler mockHandler = mock(JwtHandshakeHandler.class);

        // When
        WebSocketConfig config = new WebSocketConfig(mockHandler);

        // Then
        assertNotNull(config);
    }

    @Test
    void testWebSocketConfigImplementsInterface() {
        // Given & When
        WebSocketConfig config = new WebSocketConfig(jwtHandshakeHandler);

        // Then - Verify it implements the required interface
        assertTrue(config instanceof org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer);
    }

    @Test
    void testConfigureMessageBrokerMethodExists() {
        // Given
        MessageBrokerRegistry registry = mock(MessageBrokerRegistry.class);

        // When & Then - Should not throw any exceptions
        assertDoesNotThrow(() -> webSocketConfig.configureMessageBroker(registry));

        verify(registry).enableSimpleBroker("/topic", "/queue");
        verify(registry).setApplicationDestinationPrefixes("/app");
        verify(registry).setUserDestinationPrefix("/user");
    }

    @Test
    void testRegisterStompEndpointsMethodExists() {
        // Given
        StompEndpointRegistry registry = mock(StompEndpointRegistry.class);
        StompWebSocketEndpointRegistration registration = mock(StompWebSocketEndpointRegistration.class);
        when(registry.addEndpoint("/ws")).thenReturn(registration);
        when(registration.setHandshakeHandler(any())).thenReturn(registration);
        when(registration.setAllowedOriginPatterns("*")).thenReturn(registration);

        // When & Then - Should not throw any exceptions
        assertDoesNotThrow(() -> webSocketConfig.registerStompEndpoints(registry));
    }

    @Test
    void testJwtHandshakeHandlerInjection() {
        // Given
        JwtHandshakeHandler testHandler = mock(JwtHandshakeHandler.class);
        WebSocketConfig config = new WebSocketConfig(testHandler);

        StompEndpointRegistry registry = mock(StompEndpointRegistry.class);
        StompWebSocketEndpointRegistration registration = mock(StompWebSocketEndpointRegistration.class);
        when(registry.addEndpoint("/ws")).thenReturn(registration);
        when(registration.setHandshakeHandler(testHandler)).thenReturn(registration);
        when(registration.setAllowedOriginPatterns("*")).thenReturn(registration);

        // When
        config.registerStompEndpoints(registry);

        // Then
        verify(registration).setHandshakeHandler(testHandler);
    }

    private void assertNotNull(Object obj) {
        if (obj == null) {
            throw new AssertionError("Object should not be null");
        }
    }

    private void assertTrue(boolean condition) {
        if (!condition) {
            throw new AssertionError("Condition should be true");
        }
    }

    private void assertDoesNotThrow(Runnable runnable) {
        try {
            runnable.run();
        } catch (Exception e) {
            throw new AssertionError("Should not throw exception", e);
        }
    }
}