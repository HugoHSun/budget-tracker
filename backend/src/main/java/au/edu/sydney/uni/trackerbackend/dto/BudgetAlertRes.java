package au.edu.sydney.uni.trackerbackend.dto;

public record BudgetAlertRes (
    Long id,
    Integer thresholdPercent
) {}
