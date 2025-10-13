package au.edu.sydney.uni.trackerbackend.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ErrorResTest {

    @Test
    void testErrorResConstructorAndGetters() {
        // Given
        String error = "VALIDATION_ERROR";
        String message = "Invalid input provided";

        // When
        ErrorRes errorRes = new ErrorRes(error, message);

        // Then
        assertEquals(error, errorRes.error());
        assertEquals(message, errorRes.message());
    }

    @Test
    void testErrorResWithNullValues() {
        // Given
        String error = null;
        String message = null;

        // When
        ErrorRes errorRes = new ErrorRes(error, message);

        // Then
        assertNull(errorRes.error());
        assertNull(errorRes.message());
    }

    @Test
    void testErrorResEquality() {
        // Given
        ErrorRes errorRes1 = new ErrorRes("NOT_FOUND", "Resource not found");
        ErrorRes errorRes2 = new ErrorRes("NOT_FOUND", "Resource not found");

        // Then
        assertEquals(errorRes1, errorRes2);
        assertEquals(errorRes1.hashCode(), errorRes2.hashCode());
    }

    @Test
    void testErrorResInequality() {
        // Given
        ErrorRes errorRes1 = new ErrorRes("NOT_FOUND", "Resource not found");
        ErrorRes errorRes2 = new ErrorRes("BAD_REQUEST", "Invalid request");

        // Then
        assertNotEquals(errorRes1, errorRes2);
    }

    @Test
    void testErrorResToString() {
        // Given
        ErrorRes errorRes = new ErrorRes("UNAUTHORIZED", "Access denied");

        // When
        String toString = errorRes.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("UNAUTHORIZED"));
        assertTrue(toString.contains("Access denied"));
    }
}