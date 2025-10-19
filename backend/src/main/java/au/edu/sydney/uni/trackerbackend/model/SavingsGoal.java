package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

@Entity
@Getter @Setter @NoArgsConstructor
public class SavingsGoal extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = true)
    private String description;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal targetAmount;

    /** Manually contributed by user */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal contributedAmount = BigDecimal.ZERO;

    @Column(nullable = true)
    private LocalDate endDate;

    @OneToMany(mappedBy = "goal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GoalAlert> alerts = new ArrayList<>();
}
