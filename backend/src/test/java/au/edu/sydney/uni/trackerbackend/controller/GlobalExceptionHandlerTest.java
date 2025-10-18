package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.ErrorRes;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @Mock
    private HttpServletRequest httpServletRequest;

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
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate entry");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("CONFLICT", response.getBody().error());
        assertEquals("Duplicate entry", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionBadRequest() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("BAD_REQUEST", response.getBody().error());
        assertEquals("Invalid request", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionDefault() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Server error");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ERROR", response.getBody().error());
        assertEquals("Server error", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionWithoutReason() {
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
        FieldError fieldError = new FieldError("objectName", "fieldName", "Field is required");

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleValidation(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().error());
        assertEquals("fieldName: Field is required", response.getBody().message());
    }

    @Test
    void testHandleMethodArgumentNotValidExceptionNoFieldErrors() {
        // Given
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());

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
        when(httpServletRequest.getMethod()).thenReturn("POST");
        when(httpServletRequest.getRequestURI()).thenReturn("/api/test");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleAny(exception, httpServletRequest);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INTERNAL_ERROR", response.getBody().error());
        assertEquals("An unexpected error occurred", response.getBody().message());

        verify(httpServletRequest).getMethod();
        verify(httpServletRequest).getRequestURI();
    }

    @Test
    void testHandleGenericExceptionWithNullRequest() {
        // Given
        Exception exception = new RuntimeException("Unexpected error");
        HttpServletRequest nullRequest = mock(HttpServletRequest.class);
        when(nullRequest.getMethod()).thenReturn("GET");
        when(nullRequest.getRequestURI()).thenReturn("/api/unknown");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleAny(exception, nullRequest);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INTERNAL_ERROR", response.getBody().error());
        assertEquals("An unexpected error occurred", response.getBody().message());
    }

    @Test
    void testErrorResCreation() {
        // Test the ErrorRes record directly
        ErrorRes error = new ErrorRes("TEST_CODE", "Test message");
        
        assertEquals("TEST_CODE", error.error());
        assertEquals("Test message", error.message());
    }

    @Test
    void testMultipleFieldErrorsHandling() {
        // Given
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError1 = new FieldError("objectName", "field1", "Field 1 error");
        FieldError fieldError2 = new FieldError("objectName", "field2", "Field 2 error");

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError1, fieldError2));

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleValidation(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().error());
        // Should return the first error
        assertEquals("field1: Field 1 error", response.getBody().message());
    }

    @Test
    void testResponseStatusExceptionWithNullMessage() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.BAD_REQUEST, null);

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("BAD_REQUEST", response.getBody().error());
        assertEquals("BAD_REQUEST", response.getBody().message());
    }
}