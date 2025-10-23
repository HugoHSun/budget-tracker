package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
    uniqueConstraints = @UniqueConstraint(
        name = "uk_budget_alert_threshold",
        columnNames = {"budget_id", "threshold_percent"}
    ),
    indexes = {
        @Index(name = "idx_budget_alert_budget", columnList = "budget_id"),
        @Index(name = "idx_budget_alert_triggered", columnList = "triggered_at"),
        @Index(name = "idx_budget_alert_dismissed", columnList = "is_dismissed")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class BudgetAlert extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "budget_id", nullable = false)
    private MonthlyBudget budget;

    /** Percentage threshold (e.g., 50, 75, 90). */
    @Column(name = "threshold_percent", nullable = false)
    private int thresholdPercent;

    /** Timestamp when the alert last fired for this budget period; null when not triggered. */
    @Column(name = "triggered_at")
    private Instant triggeredAt;

    /** Amount spent when the alert fired (supports richer messaging in the UI). */
    @Column(name = "triggered_amount", precision = 15, scale = 2)
    private BigDecimal triggeredAmount;

    /** Latest utilisation ratio for this budget when evaluated (0.0000..1.0000). */
    @Column(name = "latest_ratio", precision = 8, scale = 4)
    private BigDecimal latestRatio;

    // User can dismiss alerts once triggered.
    @Column(name = "is_dismissed", nullable = false)
    private boolean dismissed = false;

    /** Title shown to the user when the alert is triggered. */
    @Column(name = "title", length = 150)
    private String title;

    /** Detailed message describing why the alert fired. */
    @Column(name = "message", length = 600)
    private String message;
}
