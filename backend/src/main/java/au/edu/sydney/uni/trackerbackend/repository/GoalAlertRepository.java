package au.edu.sydney.uni.trackerbackend.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import au.edu.sydney.uni.trackerbackend.model.GoalAlert;

import java.util.List;

public interface GoalAlertRepository extends JpaRepository<GoalAlert, Long> {
    boolean existsByUserIdAndGoalIdAndThresholdPercentAndPolicyVersion(
        Long userId, Long goalId, int thresholdPercent, int policyVersion);

    @EntityGraph(attributePaths = "goal")
    List<GoalAlert> findByUserIdAndDismissedOrderByCreatedAtDesc(Long userId, boolean dismissed);

    long countByUserIdAndDismissed(Long userId, boolean dismissed);
}
