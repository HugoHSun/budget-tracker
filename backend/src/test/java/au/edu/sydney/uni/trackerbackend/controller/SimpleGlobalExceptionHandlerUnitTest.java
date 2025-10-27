package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.ErrorRes;
import jakarta.servlet.http.HttpServletRequest;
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
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SimpleGlobalExceptionHandlerUnitTest {

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @BeforeEach
    void setUp() {
        // Setup is handled by @Mock and @InjectMocks annotations
    }

    @Test
    void testHandleBadCredentials() {
        // Given
        BadCredentialsException exception = new BadCredentialsException("Bad credentials");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleBadCreds(exception);

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INVALID_CREDENTIALS", response.getBody().error());
        assertEquals("Email or password is incorrect", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionUnauthorized() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token expired");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("TOKEN_INVALID_OR_EXPIRED", response.getBody().error());
        assertEquals("Token expired", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionNotFound() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("NOT_FOUND", response.getBody().error());
        assertEquals("Resource not found", response.getBody().message());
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
    void testHandleResponseStatusExceptionBadRequest() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid input");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("BAD_REQUEST", response.getBody().error());
        assertEquals("Invalid input", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionWithDefaultCase() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Server error");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ERROR", response.getBody().error());
        assertEquals("Server error", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionWithNullReason() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.NOT_FOUND);

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("NOT_FOUND", response.getBody().error());
        assertEquals("NOT_FOUND", response.getBody().message());
    }

    @Test
    void testHandleMethodArgumentNotValidException() {
        // Given
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("objectName", "email", "must be a well-formed email address");

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError));

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleValidation(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().error());
        assertEquals("email: must be a well-formed email address", response.getBody().message());
    }

    @Test
    void testHandleMethodArgumentNotValidExceptionNoFieldErrors() {
        // Given
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.emptyList());

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleValidation(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().error());
        assertEquals("Validation failed", response.getBody().message());
    }

    @Test
    void testHandleAccessDeniedException() {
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
    void testHandleHttpMessageNotReadableException() {
        // Given
        HttpMessageNotReadableException exception = mock(HttpMessageNotReadableException.class);

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleBadJson(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("MALFORMED_JSON", response.getBody().error());
        assertEquals("Request body is invalid or unreadable", response.getBody().message());
    }

    @Test
    void testHandleGenericException() {
        // Given
        Exception exception = new RuntimeException("Unexpected error");
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getMethod()).thenReturn("POST");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleAny(exception, request);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INTERNAL_ERROR", response.getBody().error());
        assertEquals("An unexpected error occurred", response.getBody().message());
        verify(request).getRequestURI();
        verify(request).getMethod();
    }

    @Test
    void testErrorResRecord() {
        // Given
        String error = "TEST_ERROR";
        String message = "Test error message";

        // When
        ErrorRes errorRes = new ErrorRes(error, message);

        // Then
        assertEquals(error, errorRes.error());
        assertEquals(message, errorRes.message());
    }

    @Test
    void testGlobalExceptionHandlerConstructor() {
        // When
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        // Then
        assertNotNull(handler);
    }

    @Test
    void testHandleValidationWithMultipleFieldErrors() {
        // Given
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError firstError = new FieldError("objectName", "email", "must be a valid email");
        FieldError secondError = new FieldError("objectName", "password", "must not be blank");

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(firstError, secondError));

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleValidation(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().error());
        assertEquals("email: must be a valid email", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionWithDifferentStatuses() {
        // Test various HTTP status codes
        HttpStatus[] statuses = {
                HttpStatus.UNAUTHORIZED,
                HttpStatus.NOT_FOUND,
                HttpStatus.CONFLICT,
                HttpStatus.BAD_REQUEST,
                HttpStatus.INTERNAL_SERVER_ERROR,
                HttpStatus.FORBIDDEN
        };

        String[] expectedCodes = {
                "TOKEN_INVALID_OR_EXPIRED",
                "NOT_FOUND",
                "CONFLICT",
                "BAD_REQUEST",
                "ERROR",
                "ERROR"
        };

        for (int i = 0; i < statuses.length; i++) {
            // Given
            ResponseStatusException exception = new ResponseStatusException(statuses[i], "Test message");

            // When
            ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

            // Then
            assertEquals(statuses[i], response.getStatusCode());
            assertEquals(expectedCodes[i], response.getBody().error());
            assertEquals("Test message", response.getBody().message());
        }
    }

    @Test
    void testHandleBadCredentialsWithDifferentMessages() {
        // Test with different BadCredentialsException messages
        String[] messages = { "Bad credentials", "Invalid password", "Authentication failed" };

        for (String message : messages) {
            // Given
            BadCredentialsException exception = new BadCredentialsException(message);

            // When
            ResponseEntity<ErrorRes> response = globalExceptionHandler.handleBadCreds(exception);

            // Then
            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
            assertEquals("INVALID_CREDENTIALS", response.getBody().error());
            assertEquals("Email or password is incorrect", response.getBody().message());
        }
    }

    @Test
    void testHandleAccessDeniedWithDifferentMessages() {
        // Test with different AccessDeniedException messages
        String[] messages = { "Access denied", "Insufficient privileges", "Forbidden" };

        for (String message : messages) {
            // Given
            AccessDeniedException exception = new AccessDeniedException(message);

            // When
            ResponseEntity<ErrorRes> response = globalExceptionHandler.handleAccessDenied(exception);

            // Then
            assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
            assertEquals("FORBIDDEN", response.getBody().error());
            assertEquals("You do not have permission to perform this action", response.getBody().message());
        }
    }

    @Test
    void testHandleGenericExceptionWithDifferentRequestPaths() {
        // Test with different request URIs and methods
        String[][] requestInfo = {
                { "/api/users", "GET" },
                { "/api/transactions", "POST" },
                { "/api/goals/123", "PUT" },
                { "/api/categories", "DELETE" }
        };

        for (String[] info : requestInfo) {
            // Given
            Exception exception = new NullPointerException("Null pointer");
            when(request.getRequestURI()).thenReturn(info[0]);
            when(request.getMethod()).thenReturn(info[1]);

            // When
            ResponseEntity<ErrorRes> response = globalExceptionHandler.handleAny(exception, request);

            // Then
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("INTERNAL_ERROR", response.getBody().error());
            assertEquals("An unexpected error occurred", response.getBody().message());
        }
    }

    @Test
    void testFieldErrorProcessing() {
        // Test different field error scenarios
        FieldError[] fieldErrors = {
                new FieldError("user", "email", "must be a well-formed email address"),
                new FieldError("transaction", "amount", "must be positive"),
                new FieldError("goal", "endDate", "must be a future date")
        };

        for (FieldError fieldError : fieldErrors) {
            // Given
            MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
            BindingResult bindingResult = mock(BindingResult.class);

            when(exception.getBindingResult()).thenReturn(bindingResult);
            when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError));

            // When
            ResponseEntity<ErrorRes> response = globalExceptionHandler.handleValidation(exception);

            // Then
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("VALIDATION_ERROR", response.getBody().error());
            assertTrue(response.getBody().message().contains(fieldError.getField()));
            assertTrue(response.getBody().message().contains(fieldError.getDefaultMessage()));
        }
    }
}