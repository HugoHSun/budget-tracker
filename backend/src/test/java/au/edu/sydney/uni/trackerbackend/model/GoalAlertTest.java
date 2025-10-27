package au.edu.sydney.uni.trackerbackend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GoalAlertTest {

    @Test
    void testGoalAlertNoArgsConstructor() {
        // When
        GoalAlert alert = new GoalAlert();

        // Then
        assertNotNull(alert);
        assertFalse(alert.isDismissed()); // Default value
    }

    @Test
    void testGoalAlertSettersAndGetters() {
        // Given
        GoalAlert alert = new GoalAlert();
        SavingsGoal goal = new SavingsGoal();
        int thresholdPercent = 50;
        boolean dismissed = true;

        // When
        alert.setGoal(goal);
        alert.setThresholdPercent(thresholdPercent);
        alert.setDismissed(dismissed);

        // Then
        assertEquals(goal, alert.getGoal());
        assertEquals(thresholdPercent, alert.getThresholdPercent());
        assertTrue(alert.isDismissed());
    }

    @Test
    void testGoalAlertDefaultDismissedState() {
        // When
        GoalAlert alert = new GoalAlert();

        // Then
        assertFalse(alert.isDismissed());
    }

    @Test
    void testGoalAlertInheritanceFromBaseModel() {
        // Given
        GoalAlert alert = new GoalAlert();

        // Then
        assertInstanceOf(BaseModel.class, alert);
    }
}