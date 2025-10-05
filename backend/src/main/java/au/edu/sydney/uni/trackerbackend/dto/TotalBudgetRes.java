package au.edu.sydney.uni.trackerbackend.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record TotalBudgetRes (
    Long id,
    BigDecimal plannedAmount,
    List<BudgetAlertRes> alerts
) {}
