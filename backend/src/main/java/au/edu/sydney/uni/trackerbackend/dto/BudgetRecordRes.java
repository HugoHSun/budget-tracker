package au.edu.sydney.uni.trackerbackend.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public record BudgetRecordRes(
    Long id,
    YearMonth yearMonth,
    CategoryRes category,
    BigDecimal plannedAmount
) {}
