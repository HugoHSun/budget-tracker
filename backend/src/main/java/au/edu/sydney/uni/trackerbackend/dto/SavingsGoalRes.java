package au.edu.sydney.uni.trackerbackend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SavingsGoalRes(
    Long id,
    String name,
    String description,
    BigDecimal contributedAmount,
    BigDecimal targetAmount,
    LocalDate createdAt,
    LocalDate endDate
) { }
