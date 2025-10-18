package au.edu.sydney.uni.trackerbackend.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record MonthlyBudgetRes(
    TotalBudgetRes totalBudget,
    YearMonth yearMonth,
    List<CategoryBudgetRes> categoryBudgetsList
) { }
