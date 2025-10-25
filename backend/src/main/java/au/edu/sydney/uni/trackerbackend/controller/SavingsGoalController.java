package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.service.GoalAlertService;
import au.edu.sydney.uni.trackerbackend.service.SavingsGoalService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class SavingsGoalController {

    private final SavingsGoalService goalService;
    private final GoalAlertService alertService;

    public record CreateOrUpdateGoalReq(
        @NotBlank
        String name,

        @Size(max = 200, message = "Description can not exceed 200 characters")
        String description,

        @Positive @Min(value = 1, message = "Target amount must be at least $1")
        BigDecimal target,

        @Future
        LocalDate endDate
    ) {}

    public record ContributeGoalReq (
        @Positive @Min(value = 1, message = "Amount to contribute must be at least $1")
        BigDecimal amount
    ) {}

    public record GoalAlertMsg(Long id, String title, String message, Instant createdAt) {}

    public record GoalAlertListRes(
        long count,
        List<GoalAlertMsg> items
    ) {}

    public record GoalThresholdsRes(List<Integer> thresholds) {}

    public record UpdateGoalThresholdsReq(
        List<@NotNull @Min(1) @Max(100) Integer> thresholds
    ) {}


    @GetMapping
    public ResponseEntity<List<SavingsGoalRes>> getAllSavingsGoals(@AuthenticationPrincipal(expression = "id") long userId){
        List<SavingsGoalRes> savingsGoals = goalService.getAllGoals(userId);
        return ResponseEntity.ok(savingsGoals);
    }

    // List + count in one response
    @GetMapping("/alerts")
    public ResponseEntity<GoalAlertListRes> getVisibleAlertsWithCount(
        @AuthenticationPrincipal(expression = "id") long userId) {
        return ResponseEntity.ok(alertService.getVisibleAlertsWithCount(userId));
    }

    // Dismiss a single alert (idempotent)
    @PatchMapping("/alerts/{alertId}")
    public ResponseEntity<Void> dismissAlert(
        @AuthenticationPrincipal(expression = "id") long userId,
        @PathVariable long alertId) {
        alertService.dismissAlert(userId, alertId);
        return ResponseEntity.noContent().build(); // 204
    }

    @GetMapping("/thresholds")
    public ResponseEntity<GoalThresholdsRes> getGoalThresholds(
        @AuthenticationPrincipal(expression = "id") long userId
    ) {
        return ResponseEntity.ok(new GoalThresholdsRes(goalService.getGoalAlertThresholds(userId)));
    }

    @PutMapping("/thresholds")
    public ResponseEntity<GoalThresholdsRes> updateGoalThresholds(
        @AuthenticationPrincipal(expression = "id") long userId,
        @Valid @RequestBody UpdateGoalThresholdsReq request
    ) {
        return ResponseEntity.ok(
            new GoalThresholdsRes(goalService.updateGoalAlertThresholds(userId, request.thresholds()))
        );
    }

    @PostMapping
    public ResponseEntity<SavingsGoalRes> create(
        @AuthenticationPrincipal(expression = "id") long userId,
        @Valid @RequestBody CreateOrUpdateGoalReq request
    ) {
        SavingsGoalRes newGoal = goalService.createSavingsGoal(userId, request.name(), request.description(), request.target(), request.endDate());
        var location = "/api/goals/" + newGoal.id();
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .header(HttpHeaders.LOCATION, location)
            .body(newGoal);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SavingsGoalRes> update(
        @AuthenticationPrincipal(expression = "id") long userId,
        @PathVariable Long id,
        @Valid @RequestBody CreateOrUpdateGoalReq request
    ) {
        SavingsGoalRes updatedGoal = goalService.updateSavingsGoal(userId, id, request.name(), request.description(), request.target(), request.endDate());
        var location = "/api/goals/" + updatedGoal.id();
        return ResponseEntity
            .status(HttpStatus.OK)
            .header(HttpHeaders.LOCATION, location)
            .body(updatedGoal);
    }

    @PostMapping("/{id}/contribute")
    public ResponseEntity<SavingsGoalRes> contribute(
        @AuthenticationPrincipal(expression = "id") long userId,
        @PathVariable Long id,
        @Valid @RequestBody ContributeGoalReq request
    ) {
        SavingsGoalRes updatedGoal = goalService.contributeSavingsGoal(userId, id, request.amount());
        var location = "/api/goals/" + updatedGoal.id();
        return ResponseEntity
            .status(HttpStatus.OK)
            .header(HttpHeaders.LOCATION, location)
            .body(updatedGoal);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @AuthenticationPrincipal(expression = "id") Long userId,
        @PathVariable Long id
    ) {
        goalService.deleteSavingsGoal(userId, id);
        return ResponseEntity.noContent().build();
    }
}
