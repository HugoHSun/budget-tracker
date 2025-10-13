package au.edu.sydney.uni.trackerbackend.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class SavingsGoalTest {

    @Test
    void testSavingsGoalNoArgsConstructor() {
        // When
        SavingsGoal goal = new SavingsGoal();

        // Then
        assertNotNull(goal);
        assertEquals(BigDecimal.ZERO, goal.getContributedAmount()); // Default value
        assertNotNull(goal.getAlerts());
        assertTrue(goal.getAlerts().isEmpty());
    }

    @Test
    void testSavingsGoalSettersAndGetters() {
        // Given
        SavingsGoal goal = new SavingsGoal();
        User user = new User();
        String name = "Emergency Fund";
        String description = "Save for emergency expenses";
        BigDecimal targetAmount = new BigDecimal("5000.00");
        BigDecimal contributedAmount = new BigDecimal("1500.00");
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        // When
        goal.setUser(user);
        goal.setName(name);
        goal.setDescription(description);
        goal.setTargetAmount(targetAmount);
        goal.setContributedAmount(contributedAmount);
        goal.setEndDate(endDate);

        // Then
        assertEquals(user, goal.getUser());
        assertEquals(name, goal.getName());
        assertEquals(description, goal.getDescription());
        assertEquals(targetAmount, goal.getTargetAmount());
        assertEquals(contributedAmount, goal.getContributedAmount());
        assertEquals(endDate, goal.getEndDate());
    }

    @Test
    void testSavingsGoalDefaultContributedAmount() {
        // When
        SavingsGoal goal = new SavingsGoal();

        // Then
        assertEquals(BigDecimal.ZERO, goal.getContributedAmount());
    }

    @Test
    void testSavingsGoalWithNullEndDate() {
        // Given
        SavingsGoal goal = new SavingsGoal();

        // When
        goal.setEndDate(null);

        // Then
        assertNull(goal.getEndDate());
    }

    @Test
    void testSavingsGoalWithNullDescription() {
        // Given
        SavingsGoal goal = new SavingsGoal();

        // When
        goal.setDescription(null);

        // Then
        assertNull(goal.getDescription());
    }

    @Test
    void testSavingsGoalAlertsInitialization() {
        // When
        SavingsGoal goal = new SavingsGoal();

        // Then
        assertNotNull(goal.getAlerts());
        assertTrue(goal.getAlerts().isEmpty());
    }

    @Test
    void testSavingsGoalInheritanceFromBaseModel() {
        // Given
        SavingsGoal goal = new SavingsGoal();

        // Then
        assertInstanceOf(BaseModel.class, goal);
    }
}