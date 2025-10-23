package au.edu.sydney.uni.trackerbackend.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import au.edu.sydney.uni.trackerbackend.model.GoalAlert;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface GoalAlertRepository extends JpaRepository<GoalAlert, Long> {
    boolean existsByUserIdAndGoalIdAndThresholdPercentAndPolicyVersion(
        Long userId, Long goalId, int thresholdPercent, int policyVersion);

    @EntityGraph(attributePaths = "goal")
    List<GoalAlert> findByUserIdAndDismissedOrderByCreatedAtDesc(Long userId, boolean dismissed);

    long countByUserIdAndDismissed(Long userId, boolean dismissed);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
     update GoalAlert a
        set a.dismissed = true,
            a.dismissedAt = :now
      where a.id = :id
        and a.user.id = :userId
        and a.dismissed = false
     """)
    int dismissByIdAndUserId(@Param("id") long id,
                             @Param("userId") long userId,
                             @Param("now") Instant now);

    boolean existsByIdAndUserId(long id, long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from GoalAlert a where a.user.id = :userId")
    int deleteByUserId(@Param("userId") long userId);

    List<GoalAlert> findByGoalId(Long goalId);
}
