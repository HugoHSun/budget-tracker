package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.ErrorRes;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SimpleGlobalExceptionHandlerTest {

    private GlobalExceptionHandler globalExceptionHandler;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpMessageNotReadableException httpMessageNotReadableException;

    @BeforeEach
    void setUp() {
        globalExceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void testHandleBadCredentials() {
        // Given
        BadCredentialsException exception = new BadCredentialsException("Invalid credentials");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleBadCreds(exception);

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INVALID_CREDENTIALS", response.getBody().error());
        assertEquals("Email or password is incorrect", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionNotFound() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("NOT_FOUND", response.getBody().error());
        assertEquals("User not found", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionConflict() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("CONFLICT", response.getBody().error());
        assertEquals("Email already exists", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionForbidden() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ERROR", response.getBody().error());
        assertEquals("Access denied", response.getBody().message());
    }

    @Test
    void testHandleAccessDenied() {
        // Given
        AccessDeniedException exception = new AccessDeniedException("Access denied");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleAccessDenied(exception);

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("FORBIDDEN", response.getBody().error());
        assertEquals("You do not have permission to perform this action", response.getBody().message());
    }

    @Test
    void testHandleMalformedJson() {
        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleBadJson(httpMessageNotReadableException);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("MALFORMED_JSON", response.getBody().error());
        assertEquals("Request body is invalid or unreadable", response.getBody().message());
    }

    @Test
    void testHandleGenericException() {
        // Given
        RuntimeException exception = new RuntimeException("Unexpected error");
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/test");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleAny(exception, request);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INTERNAL_ERROR", response.getBody().error());
        assertEquals("An unexpected error occurred", response.getBody().message());
    }
}