package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "user_goal_threshold_policy",
    uniqueConstraints = @UniqueConstraint(name = "uk_user_policy", columnNames = "user_id")
)
@Getter @Setter @NoArgsConstructor
public class UserGoalThresholdPolicy extends BaseModel {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /** Bump this when the user updates their thresholds in settings. */
    @Column(name = "policy_version", nullable = false)
    private int policyVersion = 1;

    /**
     * Store thresholds as integers (25, 50, 75, 100).
     * ElementCollection keeps it portable (no DB-specific JSON type).
     */
    @ElementCollection
    @CollectionTable(
        name = "user_goal_thresholds",
        joinColumns = @JoinColumn(name = "policy_id"),
        uniqueConstraints = @UniqueConstraint(
            name = "uk_policy_threshold",
            columnNames = {"policy_id", "threshold_percent"}
        ),
        indexes = @Index(name = "idx_policy_threshold", columnList = "threshold_percent")
    )
    @Column(name = "threshold_percent", nullable = false)
    private List<Integer> thresholds = new ArrayList<>();
}
