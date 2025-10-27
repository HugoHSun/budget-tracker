package au.edu.sydney.uni.trackerbackend.errors;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.jupiter.api.Assertions.*;

class NegativeAmountExceptionTest {

    @Test
    void testNegativeAmountExceptionMessage() {
        // Given
        String message = "Amount cannot be negative";

        // When
        NegativeAmountException exception = new NegativeAmountException(message);

        // Then
        assertEquals(message, exception.getMessage());
    }

    @Test
    void testNegativeAmountExceptionWithNullMessage() {
        // When
        NegativeAmountException exception = new NegativeAmountException(null);

        // Then
        assertNull(exception.getMessage());
    }

    @Test
    void testNegativeAmountExceptionResponseStatus() {
        // Given
        NegativeAmountException exception = new NegativeAmountException("Test message");

        // When
        ResponseStatus responseStatus = exception.getClass().getAnnotation(ResponseStatus.class);

        // Then
        assertNotNull(responseStatus);
        assertEquals(HttpStatus.BAD_REQUEST, responseStatus.value());
        assertEquals("Expense must be positive", responseStatus.reason());
    }

    @Test
    void testNegativeAmountExceptionInheritance() {
        // Given
        NegativeAmountException exception = new NegativeAmountException("Test");

        // Then
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void testNegativeAmountExceptionStackTrace() {
        // Given
        String message = "Test exception";

        // When
        NegativeAmountException exception = new NegativeAmountException(message);

        // Then
        assertNotNull(exception.getStackTrace());
        assertTrue(exception.getStackTrace().length > 0);
    }
}