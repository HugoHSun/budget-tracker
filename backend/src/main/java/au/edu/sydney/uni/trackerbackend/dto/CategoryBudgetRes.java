package au.edu.sydney.uni.trackerbackend.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record CategoryBudgetRes (
    Long id,
    CategoryRes category,
    BigDecimal plannedAmount,
    List<BudgetAlertRes> alerts
) {}
