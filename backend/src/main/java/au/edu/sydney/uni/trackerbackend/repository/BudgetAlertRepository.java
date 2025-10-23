package au.edu.sydney.uni.trackerbackend.repository;

import au.edu.sydney.uni.trackerbackend.model.BudgetAlert;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface BudgetAlertRepository extends JpaRepository<BudgetAlert, Long> {

    @EntityGraph(attributePaths = {"budget", "budget.category"})
    List<BudgetAlert> findByBudgetUserIdAndDismissedFalseAndTriggeredAtNotNullOrderByTriggeredAtDesc(Long userId);

    long countByBudgetUserIdAndDismissedFalseAndTriggeredAtNotNull(Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update BudgetAlert a
           set a.dismissed = true
         where a.id = :alertId
           and a.budget.user.id = :userId
           and a.dismissed = false
    """)
    int dismissByIdAndUserId(@Param("alertId") long alertId,
                             @Param("userId") long userId);

    boolean existsByIdAndBudgetUserId(long id, long userId);
}
