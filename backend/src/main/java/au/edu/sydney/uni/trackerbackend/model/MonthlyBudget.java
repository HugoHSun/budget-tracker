package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter @NoArgsConstructor
@Table(
    name="monthly_budget",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "year_month", "category_id"})
    },
    indexes = {
        @Index(name = "idx_user_year_month_category", columnList = "user_id,year_month,category_id")
    }
)
public class MonthlyBudget extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @Convert(converter = YearMonthConverter.class)
    @Column(nullable = false)
    private YearMonth yearMonth;

    /** NULL => total budget;
    non-null => category-specific */
    @ManyToOne(fetch = FetchType.LAZY)
    private Category category;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal plannedAmount;

    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BudgetAlert> alerts = new ArrayList<>();
}
