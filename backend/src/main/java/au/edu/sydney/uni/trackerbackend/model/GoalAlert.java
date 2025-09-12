package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor
public class GoalAlert extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private SavingsGoal goal;

    @Column(nullable = false)
    private int thresholdPercent;

    @Column(nullable = false)
    private boolean dismissed = false;
}
