package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "goal_alert",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_alert_user_goal_threshold_policy",
        columnNames = {"user_id", "goal_id", "threshold_percent", "policy_version"}
    ),
    indexes = {
        @Index(name = "idx_alert_user_dismissed", columnList = "user_id,dismissed"),
        @Index(name = "idx_alert_goal", columnList = "goal_id")
    }
)
@Getter @Setter @NoArgsConstructor
public class GoalAlert extends BaseModel {
    /** Who owns the alert (denormalized for fast queries and permission checks) */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Which goal it belongs to */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goal_id", nullable = false)
    private SavingsGoal goal;

    /** e.g., 25 / 50 / 75 / 100 */
    @Column(name = "threshold_percent", nullable = false)
    private int thresholdPercent;

    /** 0.0000..1.0000 (use BigDecimal to avoid double rounding issues) */
    @Column(name = "progress_ratio", precision = 8, scale = 4, nullable = false)
    private BigDecimal progressRatio;

    @Column(name = "dismissed", nullable = false)
    private boolean dismissed = false;

    @Column(name = "dismissed_at")
    private Instant dismissedAt;

    /** Threshold policy version used when this alert was created */
    @Column(name = "policy_version", nullable = false)
    private int policyVersion;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "message", nullable = false, length = 500)
    private String message;
}
