package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.ErrorRes;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.orm.jpa.JpaSystemException;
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
        // given
        BadCredentialsException exception = new BadCredentialsException("Bad credentials");

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleBadCreds(exception);

        // then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INVALID_CREDENTIALS", response.getBody().error());
        assertEquals("Email or password is incorrect", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionUnauthorized() {
        // given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token expired");

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("TOKEN_INVALID_OR_EXPIRED", response.getBody().error());
        assertEquals("Token expired", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionNotFound() {
        // given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("NOT_FOUND", response.getBody().error());
        assertEquals("Resource not found", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionConflict() {
        // given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate entry");

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("CONFLICT", response.getBody().error());
        assertEquals("Duplicate entry", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionBadRequest() {
        // given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request");

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("BAD_REQUEST", response.getBody().error());
        assertEquals("Invalid request", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionDefault() {
        // given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Server error");

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ERROR", response.getBody().error());
        assertEquals("Server error", response.getBody().message());
    }

    @Test
    void testHandleResponseStatusExceptionWithoutReason() {
        // given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.NOT_FOUND);

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("NOT_FOUND", response.getBody().error());
        assertEquals("NOT_FOUND", response.getBody().message());
    }

    @Test
    void testHandleMethodArgumentNotValidException() {
        // given
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("objectName", "fieldName", "Field is required");

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleValidation(exception);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().error());
        assertEquals("fieldName: Field is required", response.getBody().message());
    }

    @Test
    void testHandleMethodArgumentNotValidExceptionNoFieldErrors() {
        // given
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleValidation(exception);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().error());
        assertEquals("Validation failed", response.getBody().message());
    }

    @Test
    void testHandleValidation() {
        // Given
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("objectName", "field", "must not be null");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleValidation(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().error());
        assertEquals("field: must not be null", response.getBody().message());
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
    void testHandleHttpMessageNotReadableException() {
        // given
        HttpMessageNotReadableException exception = mock(HttpMessageNotReadableException.class);

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleBadJson(exception);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("MALFORMED_JSON", response.getBody().error());
        assertEquals("Request body is invalid or unreadable", response.getBody().message());
    }

    @Test
    void testHandleJpaSystemException() {
        // Given
        JpaSystemException exception = new JpaSystemException(
                new RuntimeException("Category budget sum exceeds total budget amount"));

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleJpaSystemException(exception);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("BUSINESS_RULE_VIOLATION", response.getBody().error());
        assertEquals("Category budget sum exceeds total budget amount", response.getBody().message());
    }

    @Test
    void testHandleGenericException() {
        // given
        Exception exception = new RuntimeException("Unexpected error");
        when(httpServletRequest.getMethod()).thenReturn("POST");
        when(httpServletRequest.getRequestURI()).thenReturn("/api/test");

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleAny(exception, httpServletRequest);

        // then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INTERNAL_ERROR", response.getBody().error());
        assertEquals("An unexpected error occurred", response.getBody().message());

        verify(httpServletRequest).getMethod();
        verify(httpServletRequest).getRequestURI();
    }

    @Test
    void testHandleGenericExceptionWithNullRequest() {
        // given
        Exception exception = new RuntimeException("Unexpected error");
        HttpServletRequest nullRequest = mock(HttpServletRequest.class);
        when(nullRequest.getMethod()).thenReturn("GET");
        when(nullRequest.getRequestURI()).thenReturn("/api/unknown");

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleAny(exception, nullRequest);

        // then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INTERNAL_ERROR", response.getBody().error());
        assertEquals("An unexpected error occurred", response.getBody().message());
    }

    @Test
    void testErrorResCreation() {
        // test the ErrorRes record directly
        ErrorRes error = new ErrorRes("TEST_CODE", "Test message");

        assertEquals("TEST_CODE", error.error());
        assertEquals("Test message", error.message());
    }

    @Test
    void testMultipleFieldErrorsHandling() {
        // given
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError1 = new FieldError("objectName", "field1", "Field 1 error");
        FieldError fieldError2 = new FieldError("objectName", "field2", "Field 2 error");

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError1, fieldError2));

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleValidation(exception);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().error());
        // should return the first error
        assertEquals("field1: Field 1 error", response.getBody().message());
    }

    @Test
    void testResponseStatusExceptionWithNullMessage() {
        // given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.BAD_REQUEST, null);

        // when
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleRSE(exception);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("BAD_REQUEST", response.getBody().error());
        assertEquals("BAD_REQUEST", response.getBody().message());
    }

    @Test
    void testHandleAny() {
        // Given
        Exception exception = new RuntimeException("Unexpected error");
        when(httpServletRequest.getRequestURI()).thenReturn("/api/test");
        when(httpServletRequest.getMethod()).thenReturn("POST");

        // When
        ResponseEntity<ErrorRes> response = globalExceptionHandler.handleAny(exception, httpServletRequest);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INTERNAL_ERROR", response.getBody().error());
        assertEquals("An unexpected error occurred", response.getBody().message());
    }
}