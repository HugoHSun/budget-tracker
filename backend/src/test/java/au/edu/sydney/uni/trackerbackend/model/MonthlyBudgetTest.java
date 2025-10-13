package au.edu.sydney.uni.trackerbackend.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;

class MonthlyBudgetTest {

    @Test
    void testMonthlyBudgetNoArgsConstructor() {
        // When
        MonthlyBudget budget = new MonthlyBudget();

        // Then
        assertNotNull(budget);
        assertNotNull(budget.getAlerts());
        assertTrue(budget.getAlerts().isEmpty());
    }

    @Test
    void testMonthlyBudgetSettersAndGetters() {
        // Given
        MonthlyBudget budget = new MonthlyBudget();
        User user = new User();
        YearMonth yearMonth = YearMonth.of(2023, 10);
        Category category = new Category();
        BigDecimal plannedAmount = new BigDecimal("1000.00");

        // When
        budget.setUser(user);
        budget.setYearMonth(yearMonth);
        budget.setCategory(category);
        budget.setPlannedAmount(plannedAmount);

        // Then
        assertEquals(user, budget.getUser());
        assertEquals(yearMonth, budget.getYearMonth());
        assertEquals(category, budget.getCategory());
        assertEquals(plannedAmount, budget.getPlannedAmount());
    }

    @Test
    void testMonthlyBudgetWithNullCategory() {
        // Given
        MonthlyBudget budget = new MonthlyBudget();

        // When
        budget.setCategory(null);

        // Then
        assertNull(budget.getCategory());
    }

    @Test
    void testMonthlyBudgetAlertsInitialization() {
        // When
        MonthlyBudget budget = new MonthlyBudget();

        // Then
        assertNotNull(budget.getAlerts());
        assertTrue(budget.getAlerts().isEmpty());
    }

    @Test
    void testMonthlyBudgetInheritanceFromBaseModel() {
        // Given
        MonthlyBudget budget = new MonthlyBudget();

        // Then
        assertInstanceOf(BaseModel.class, budget);
    }
}