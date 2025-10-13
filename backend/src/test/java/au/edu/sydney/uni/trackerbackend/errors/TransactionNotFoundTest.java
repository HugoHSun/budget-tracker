package au.edu.sydney.uni.trackerbackend.errors;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.jupiter.api.Assertions.*;

class TransactionNotFoundTest {

    @Test
    void testTransactionNotFoundMessage() {
        // Given
        String message = "Transaction with ID 123 not found";

        // When
        TransactionNotFound exception = new TransactionNotFound(message);

        // Then
        assertEquals(message, exception.getMessage());
    }

    @Test
    void testTransactionNotFoundWithNullMessage() {
        // When
        TransactionNotFound exception = new TransactionNotFound(null);

        // Then
        assertNull(exception.getMessage());
    }

    @Test
    void testTransactionNotFoundResponseStatus() {
        // Given
        TransactionNotFound exception = new TransactionNotFound("Test message");

        // When
        ResponseStatus responseStatus = exception.getClass().getAnnotation(ResponseStatus.class);

        // Then
        assertNotNull(responseStatus);
        assertEquals(HttpStatus.BAD_REQUEST, responseStatus.value());
        assertEquals("Transaction Not Found", responseStatus.reason());
    }

    @Test
    void testTransactionNotFoundInheritance() {
        // Given
        TransactionNotFound exception = new TransactionNotFound("Test");

        // Then
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void testTransactionNotFoundStackTrace() {
        // Given
        String message = "Test exception";

        // When
        TransactionNotFound exception = new TransactionNotFound(message);

        // Then
        assertNotNull(exception.getStackTrace());
        assertTrue(exception.getStackTrace().length > 0);
    }

    @Test
    void testTransactionNotFoundWithDetailedMessage() {
        // Given
        Long transactionId = 999L;
        Long userId = 1L;
        String message = String.format("Transaction %d not found for user %d", transactionId, userId);

        // When
        TransactionNotFound exception = new TransactionNotFound(message);

        // Then
        assertEquals(message, exception.getMessage());
        assertTrue(exception.getMessage().contains("999"));
        assertTrue(exception.getMessage().contains("1"));
    }
}