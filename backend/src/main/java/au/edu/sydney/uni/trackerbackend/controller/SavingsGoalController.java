package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.model.SavingsGoal;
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
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class SavingsGoalController {

    private final SavingsGoalService goalService;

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

    @GetMapping
    public ResponseEntity<List<SavingsGoalRes>> getAllSavingsGoals(@AuthenticationPrincipal(expression = "id") long userId){
        List<SavingsGoalRes> savingsGoals = goalService.getAllGoals(userId);
        return ResponseEntity.ok(savingsGoals);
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
}
