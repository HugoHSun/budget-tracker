package au.edu.sydney.uni.trackerbackend.repository;

import au.edu.sydney.uni.trackerbackend.model.UserGoalThresholdPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserGoalThresholdPolicyRepository extends JpaRepository<UserGoalThresholdPolicy, Long> {
    Optional<UserGoalThresholdPolicy> findByUserId(long userId);
}
