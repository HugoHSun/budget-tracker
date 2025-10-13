package au.edu.sydney.uni.trackerbackend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BudgetAlertTest {

    @Test
    void testBudgetAlertNoArgsConstructor() {
        // When
        BudgetAlert alert = new BudgetAlert();

        // Then
        assertNotNull(alert);
        assertFalse(alert.isDismissed()); // Default value
    }

    @Test
    void testBudgetAlertSettersAndGetters() {
        // Given
        BudgetAlert alert = new BudgetAlert();
        MonthlyBudget budget = new MonthlyBudget();
        int thresholdPercent = 75;
        boolean isDismissed = true;

        // When
        alert.setBudget(budget);
        alert.setThresholdPercent(thresholdPercent);
        alert.setDismissed(isDismissed);

        // Then
        assertEquals(budget, alert.getBudget());
        assertEquals(thresholdPercent, alert.getThresholdPercent());
        assertTrue(alert.isDismissed());
    }

    @Test
    void testBudgetAlertDefaultDismissedState() {
        // When
        BudgetAlert alert = new BudgetAlert();

        // Then
        assertFalse(alert.isDismissed());
    }

    @Test
    void testBudgetAlertInheritanceFromBaseModel() {
        // Given
        BudgetAlert alert = new BudgetAlert();

        // Then
        assertInstanceOf(BaseModel.class, alert);
    }
}