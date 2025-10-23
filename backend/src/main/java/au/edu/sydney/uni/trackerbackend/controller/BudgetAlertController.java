package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.service.BudgetAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/budgets/alerts")
@RequiredArgsConstructor
public class BudgetAlertController {

    private final BudgetAlertService alertService;

    @GetMapping
    public ResponseEntity<BudgetAlertListRes> getVisibleAlerts(
        @AuthenticationPrincipal(expression = "id") long userId
    ) {
        return ResponseEntity.ok(alertService.getVisibleAlertsWithCount(userId));
    }

    @PatchMapping("/{alertId}")
    public ResponseEntity<Void> dismissAlert(
        @AuthenticationPrincipal(expression = "id") long userId,
        @PathVariable long alertId
    ) {
        alertService.dismissAlert(userId, alertId);
        return ResponseEntity.noContent().build();
    }

    public record BudgetAlertListRes(
        long count,
        List<BudgetAlertMsg> items
    ) { }

    public record BudgetAlertMsg(
        long id,
        long budgetId,
        String title,
        String message,
        int thresholdPercent,
        BigDecimal plannedAmount,
        BigDecimal triggeredAmount,
        BigDecimal latestRatio,
        YearMonth yearMonth,
        boolean totalBudget,
        CategoryRes category,
        Instant triggeredAt
    ) { }
}
