package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.model.GoalAlert;
import au.edu.sydney.uni.trackerbackend.model.SavingsGoal;
import au.edu.sydney.uni.trackerbackend.repository.GoalAlertRepository;
import au.edu.sydney.uni.trackerbackend.repository.SavingsGoalRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserGoalThresholdPolicyRepository;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class SavingsGoalService {
    private final UserRepository userRepo;
    private final SavingsGoalRepository goalRepo;
    private final NotificationService notificationService;
    private final UserGoalThresholdPolicyRepository policyRepo;
    private final GoalAlertRepository alertRepo;

    private static final int SCALE = 6;
    private static final RoundingMode RM = RoundingMode.HALF_UP;

    private void createMilestoneAlertsIfCrossed(Long userId,
                                                SavingsGoal goal,
                                                BigDecimal beforeRatio,
                                                BigDecimal afterRatio) {
        var policy = policyRepo.findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Threshold policy not found for user"));

        // detect upward crossings and insert alerts idempotently
        for (int percent : policy.getThresholds().stream().sorted().toList()) {
            BigDecimal thr = new BigDecimal(percent).movePointLeft(2); // 25 -> 0.25
            if (beforeRatio.compareTo(thr) < 0 && afterRatio.compareTo(thr) >= 0) {
                boolean exists = alertRepo.existsByUserIdAndGoalIdAndThresholdPercentAndPolicyVersion(
                    userId, goal.getId(), percent, policy.getPolicyVersion()
                );
                if (!exists) {
                    GoalAlert a = new GoalAlert();
                    a.setUser(goal.getUser());
                    a.setGoal(goal);
                    a.setThresholdPercent(percent);
                    a.setProgressRatio(afterRatio);
                    a.setPolicyVersion(policy.getPolicyVersion());
                    if (percent >= 100) {
                        a.setTitle("🏆 Goal Achieved!");
                        a.setMessage("Congrats! " + goal.getName() + " is fully achieved!");
                    } else {
                        a.setTitle("🎯 Goal Milestone Reached!");
                        a.setMessage(goal.getName() + " reached " + percent + "% — keep going!");
                    }
                    alertRepo.save(a);
                }
            }
        }
    }

    // SavingsGoal to SavingsGoalRes
    public SavingsGoalRes toRes(SavingsGoal goal) {
        LocalDate createdAt = goal.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate();
        return new SavingsGoalRes(
            goal.getId(),
            goal.getName(),
            goal.getDescription(),
            goal.getContributedAmount(),
            goal.getTargetAmount(),
            createdAt,
            goal.getEndDate()
        );
    }

    @Transactional
    public List<SavingsGoalRes> getAllGoals(Long userId) {
        List<SavingsGoal> goalsList = goalRepo.findByUserId(userId);
        List<SavingsGoalRes> goalsResList = new ArrayList<SavingsGoalRes>();
        for (SavingsGoal goal : goalsList) {
            SavingsGoalRes res = toRes(goal);
            goalsResList.add(res);
        }
        return goalsResList;
    }

    @Transactional
    public SavingsGoalRes createSavingsGoal(Long userId, String name, String description, BigDecimal targetAmount, LocalDate endDate) {
        if (targetAmount.compareTo(BigDecimal.ONE) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Target amount must be at least $1");
        }

        if (endDate != null) {
            LocalDate today = LocalDate.now();
            if (!endDate.isAfter(today)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date for savings goal must be in the future");
            }
        }

        SavingsGoal savingsGoal = new SavingsGoal();
        savingsGoal.setUser(userRepo.getReferenceById(userId));
        savingsGoal.setName(name.trim());
        savingsGoal.setDescription(description.trim());
        savingsGoal.setTargetAmount(targetAmount);
        savingsGoal.setEndDate(endDate);

        savingsGoal = goalRepo.save(savingsGoal);

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifySavingGoalsUpdate(userId);
                }
            }
        );

        return toRes(savingsGoal);
    }

    @Transactional
    public SavingsGoalRes updateSavingsGoal(Long userId, Long goalId,
                                            String name,
                                            String description,
                                            BigDecimal targetAmount,
                                            LocalDate endDate) {

        // “at least $1” -> reject strictly < 1.00 (not <= 1)
        if (targetAmount == null || targetAmount.compareTo(BigDecimal.ONE) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Target amount must be at least $1");
        }

        if (endDate != null) {
            LocalDate today = LocalDate.now();
            if (!endDate.isAfter(today)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date for savings goal must be in the future");
            }
        }

        SavingsGoal goal = goalRepo.findByUserIdAndId(userId, goalId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Savings goal not found"));

        // Snapshot BEFORE ratio using the *old* target
        BigDecimal contributed = goal.getContributedAmount() != null ? goal.getContributedAmount() : BigDecimal.ZERO;
        BigDecimal oldTarget  = goal.getTargetAmount();
        BigDecimal beforeRatio = contributed.divide(oldTarget, SCALE, RM);

        // Apply changes
        goal.setName(name == null ? goal.getName() : name.trim());
        goal.setDescription(description == null ? null : description.trim());
        goal.setTargetAmount(targetAmount);
        goal.setEndDate(endDate);
        goal = goalRepo.save(goal);

        // AFTER ratio using the *new* target
        BigDecimal afterRatio = contributed.divide(targetAmount, SCALE, RM);

        // Create alerts if any thresholds were crossed due to target change
        createMilestoneAlertsIfCrossed(userId, goal, beforeRatio, afterRatio);

        // WS fan-out after commit (both goals and alerts)
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                notificationService.notifySavingGoalsUpdate(userId);
                notificationService.notifyAlertsChanged(userId);
            }
        });

        return toRes(goal);
    }

    @Transactional
    public void deleteSavingsGoal(Long userId, Long goalId) {
        // check existence of goal under user
        SavingsGoal goal = goalRepo.findByUserIdAndId(userId, goalId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Savings goal not found"));
        goalRepo.delete(goal);
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifySavingGoalsUpdate(userId);
                    notificationService.notifyAlertsChanged(userId);
                }
            }
        );
    }

    @Transactional
    public SavingsGoalRes contributeSavingsGoal(Long userId, Long goalId, BigDecimal amountToContribute){
        // 0) Validate inputs — “at least $1” means strictly < 1.00 is invalid (not ≤ 1)
        if (amountToContribute == null || amountToContribute.compareTo(BigDecimal.ONE) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount to contribute must be at least $1");
        }

        // 1) Load the goal scoped to the user (auth boundary right here)
        SavingsGoal goal = goalRepo.findByUserIdAndId(userId, goalId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Savings goal not found"));

        BigDecimal target = goal.getTargetAmount();

        // 2) Snapshot BEFORE ratio
        BigDecimal beforeAmt = goal.getContributedAmount();
        if (beforeAmt == null) beforeAmt = BigDecimal.ZERO;
        BigDecimal beforeRatio = beforeAmt.divide(target, SCALE, RM); // 0.000000..1.000000

        // 3) Apply the contribution (IN the transaction)
        BigDecimal newContributedAmount = beforeAmt.add(amountToContribute);
        goal.setContributedAmount(newContributedAmount);
        goal = goalRepo.save(goal);

        // 4) Compute AFTER ratio
        BigDecimal afterRatio  = newContributedAmount.divide(target, SCALE, RM);

        // 5) Create alerts idempotently (unique per user+goal+threshold+policyVersion)
        createMilestoneAlertsIfCrossed(userId, goal, beforeRatio, afterRatio);

        // 6) After COMMIT: fan-out small WS messages.
        // Use afterCommit to avoid ghost pushes on rollback
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifySavingGoalsUpdate(userId);
                    notificationService.notifyAlertsChanged(userId);
                }
            }
        );
        return toRes(goal);
    }
}
