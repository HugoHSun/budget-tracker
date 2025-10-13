package au.edu.sydney.uni.trackerbackend.dto;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class SavingsGoalResTest {

    @Test
    void testSavingsGoalResConstructorAndGetters() {
        // Given
        Long id = 1L;
        String name = "Emergency Fund";
        String description = "Save for emergency expenses";
        BigDecimal contributedAmount = new BigDecimal("1500.00");
        BigDecimal targetAmount = new BigDecimal("5000.00");
        LocalDate createdAt = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        // When
        SavingsGoalRes goalRes = new SavingsGoalRes(id, name, description, contributedAmount, targetAmount, createdAt,
                endDate);

        // Then
        assertEquals(id, goalRes.id());
        assertEquals(name, goalRes.name());
        assertEquals(description, goalRes.description());
        assertEquals(contributedAmount, goalRes.contributedAmount());
        assertEquals(targetAmount, goalRes.targetAmount());
        assertEquals(createdAt, goalRes.createdAt());
        assertEquals(endDate, goalRes.endDate());
    }

    @Test
    void testSavingsGoalResWithNullValues() {
        // Given
        Long id = 2L;
        String name = "Vacation Fund";
        String description = null;
        BigDecimal contributedAmount = BigDecimal.ZERO;
        BigDecimal targetAmount = new BigDecimal("2000.00");
        LocalDate createdAt = LocalDate.now();
        LocalDate endDate = null;

        // When
        SavingsGoalRes goalRes = new SavingsGoalRes(id, name, description, contributedAmount, targetAmount, createdAt,
                endDate);

        // Then
        assertEquals(id, goalRes.id());
        assertEquals(name, goalRes.name());
        assertNull(goalRes.description());
        assertEquals(contributedAmount, goalRes.contributedAmount());
        assertEquals(targetAmount, goalRes.targetAmount());
        assertEquals(createdAt, goalRes.createdAt());
        assertNull(goalRes.endDate());
    }

    @Test
    void testSavingsGoalResEquality() {
        // Given
        LocalDate createdAt = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        SavingsGoalRes goalRes1 = new SavingsGoalRes(1L, "Emergency Fund", "Description", new BigDecimal("1500.00"),
                new BigDecimal("5000.00"), createdAt, endDate);
        SavingsGoalRes goalRes2 = new SavingsGoalRes(1L, "Emergency Fund", "Description", new BigDecimal("1500.00"),
                new BigDecimal("5000.00"), createdAt, endDate);

        // Then
        assertEquals(goalRes1, goalRes2);
        assertEquals(goalRes1.hashCode(), goalRes2.hashCode());
    }

    @Test
    void testSavingsGoalResInequality() {
        // Given
        LocalDate createdAt = LocalDate.of(2023, 1, 1);
        SavingsGoalRes goalRes1 = new SavingsGoalRes(1L, "Emergency Fund", "Description", new BigDecimal("1500.00"),
                new BigDecimal("5000.00"), createdAt, null);
        SavingsGoalRes goalRes2 = new SavingsGoalRes(2L, "Vacation Fund", "Different", new BigDecimal("800.00"),
                new BigDecimal("2000.00"), createdAt, null);

        // Then
        assertNotEquals(goalRes1, goalRes2);
    }
}