package au.edu.sydney.uni.trackerbackend.repository;

import au.edu.sydney.uni.trackerbackend.model.MonthlyBudget;
import au.edu.sydney.uni.trackerbackend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface MonthlyBudgetRepository extends JpaRepository<MonthlyBudget, Long> {
    /**
     * Finds all distinct YearMonth values for a given User.
     * The query selects the 'yearMonth' field (which is YearMonth in the Java
     * entity)
     * for all MonthlyBudget entities associated with the provided user.
     */
    @Query("SELECT DISTINCT b.yearMonth FROM MonthlyBudget b WHERE b.user.id = :userId")
    List<YearMonth> findDistinctYearMonthByUserId(@Param("userId") Long userId);

    Optional<MonthlyBudget> findByUserIdAndId(Long userId, Long id);

    // user's year-month total budget
    Optional<MonthlyBudget> findByUserIdAndYearMonthAndCategoryIsNull(Long userId, YearMonth yearMonth);

    // user's year-month category budgets
    List<MonthlyBudget> findByUserIdAndYearMonthAndCategoryIsNotNull(Long userId, YearMonth yearMonth);

    Optional<MonthlyBudget> findByUserIdAndYearMonthAndCategoryId(Long userId, YearMonth yearMonth, Long categoryId);

    @Query("SELECT b FROM MonthlyBudget b WHERE b.user.id = :userId AND b.yearMonth = :yearMonth AND b.category IS NOT NULL AND b.category.isActive = true")
    List<MonthlyBudget> findByUserIdAndYearMonthAndActiveCategory(
            @Param("userId") Long userId,
            @Param("yearMonth") YearMonth yearMonth);

    boolean existsByCategoryIdAndMonth(Long categoryId, YearMonth month);
}
