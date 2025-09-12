package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor
public class BudgetAlert extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private MonthlyBudget budget;

    /** Percentage threshold (e.g., 50, 75, 90) */
    @Column(nullable = false)
    private int thresholdPercent;

    // User can dismiss alerts once triggered
    @Column(nullable = false)
    private boolean isDismissed = false;
}
