package au.edu.sydney.uni.trackerbackend.model;

import org.junit.jupiter.api.Test;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;

class YearMonthConverterTest {

    private final YearMonthConverter converter = new YearMonthConverter();

    @Test
    void testConvertToDatabaseColumn() {
        // Given
        YearMonth yearMonth = YearMonth.of(2023, 10);

        // When
        String result = converter.convertToDatabaseColumn(yearMonth);

        // Then
        assertEquals("2023-10", result);
    }

    @Test
    void testConvertToDatabaseColumnWithNull() {
        // When
        String result = converter.convertToDatabaseColumn(null);

        // Then
        assertNull(result);
    }

    @Test
    void testConvertToEntityAttribute() {
        // Given
        String dbValue = "2023-12";

        // When
        YearMonth result = converter.convertToEntityAttribute(dbValue);

        // Then
        assertEquals(YearMonth.of(2023, 12), result);
    }

    @Test
    void testConvertToEntityAttributeWithNull() {
        // When
        YearMonth result = converter.convertToEntityAttribute(null);

        // Then
        assertNull(result);
    }

    @Test
    void testRoundTripConversion() {
        // Given
        YearMonth original = YearMonth.of(2024, 5);

        // When
        String dbValue = converter.convertToDatabaseColumn(original);
        YearMonth restored = converter.convertToEntityAttribute(dbValue);

        // Then
        assertEquals(original, restored);
    }
}