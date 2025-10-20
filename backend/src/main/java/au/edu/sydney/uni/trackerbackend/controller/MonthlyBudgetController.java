package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.MonthlyBudgetRes;
import au.edu.sydney.uni.trackerbackend.dto.BudgetRecordRes;
import au.edu.sydney.uni.trackerbackend.model.MonthlyBudget;
import au.edu.sydney.uni.trackerbackend.model.BudgetAlert;
import au.edu.sydney.uni.trackerbackend.service.MonthlyBudgetService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class MonthlyBudgetController {
    private final MonthlyBudgetService budgetService;

    public record CreateOrUpdateBudgetReq(
        Long categoryId,

        @PositiveOrZero
        BigDecimal plannedAmount,

        // @FutureOrPresent if restrict user from creating budget for the past
        YearMonth yearMonth,

        List<@Min(1) @Max(100) Integer> alerts
    ) {}

    public record BudgetCheckResponse(
        boolean exists,
        Long existingBudgetId,
        BigDecimal existingPlannedAmount,
        List<Integer> existingAlerts
    ) {}

    /**
     * Get all budgets (with active categories) under the user
     * */
    @GetMapping
    public ResponseEntity<List<MonthlyBudgetRes>> getAllMonthlyBudgets(@AuthenticationPrincipal(expression = "id") long userId) {
        List<MonthlyBudgetRes> monthlyBudgetResList = budgetService.getAllBudgets(userId);
        return ResponseEntity.ok(monthlyBudgetResList);
    }

    /**
     * API endpoint to check if a budget already exists for the given parameters.
     * The frontend uses this to decide whether to prompt the user for an update.
     *
     * @param userId The ID of the user.
     * @param yearMonth The year and month (e.g., "2025-10").
     * @param categoryId The ID of the category.
     * @return 200 OK with details if budget exists, or 200 OK with exists=false if not found.
     */
    @GetMapping("/check")
    public ResponseEntity<BudgetCheckResponse> checkBudgetExistence(
        @AuthenticationPrincipal(expression = "id") long userId,
        @RequestParam String yearMonth,
        @RequestParam(required = false) Long categoryId
    ) {
        MonthlyBudget budget = budgetService.checkExistingBudget(userId, yearMonth, categoryId);

        if (budget != null) {
            // Budget found: return 200 OK with the details the frontend needs for the update prompt
            BudgetCheckResponse response = new BudgetCheckResponse(
                true,
                budget.getId(),
                budget.getPlannedAmount(),
                budgetService.getBudgetAlertThresholds(budget)
            );
            return ResponseEntity.ok(response);
        } else {
            // Budget not found: return 200 OK with exists=false.
            BudgetCheckResponse response = new BudgetCheckResponse(
                false,
                null,
                null,
                null
            );
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping
    public ResponseEntity<BudgetRecordRes> create(
        @AuthenticationPrincipal(expression = "id") long userId,
        @Valid @RequestBody CreateOrUpdateBudgetReq request
    ) {
        Long categoryIdValue = null;
        if (request.categoryId() != null) {
            categoryIdValue = request.categoryId();
        }
        BudgetRecordRes newBudget = budgetService.createMonthlyBudget(userId, categoryIdValue, request.plannedAmount(), request.yearMonth(), request.alerts());
        var location = "/api/budgets/" + newBudget.id();
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .header(HttpHeaders.LOCATION, location)
            .body(newBudget);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BudgetRecordRes> update(
        @AuthenticationPrincipal(expression = "id") long userId,
        @PathVariable Long id,
        @Valid @RequestBody CreateOrUpdateBudgetReq request
    ) {
        Long categoryIdValue = null;
        if (request.categoryId() != null) {
            categoryIdValue = request.categoryId();
        }
        BudgetRecordRes updatedBudget = budgetService.updateMonthlyBudget(userId, id, request.yearMonth(), categoryIdValue, request.plannedAmount(), request.alerts());
        var location = "/api/budgets/" + updatedBudget.id();
        return ResponseEntity
            .status(HttpStatus.OK)
            .header(HttpHeaders.LOCATION, location)
            .body(updatedBudget);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @AuthenticationPrincipal(expression="id") long userId,
        @PathVariable Long id
    ) {
        budgetService.deleteBudget(userId, id);
        return ResponseEntity.noContent().build();
    }
}
