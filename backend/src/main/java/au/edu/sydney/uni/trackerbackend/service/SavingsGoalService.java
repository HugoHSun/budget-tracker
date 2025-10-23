package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.model.GoalAlert;
import au.edu.sydney.uni.trackerbackend.model.SavingsGoal;
import au.edu.sydney.uni.trackerbackend.model.UserGoalThresholdPolicy;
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
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.Objects;
import java.util.Set;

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

    private BigDecimal thresholdToRatio(int percent) {
        return BigDecimal.valueOf(percent).movePointLeft(2);
    }

    private BigDecimal normaliseRatio(BigDecimal ratio) {
        BigDecimal value = ratio == null ? BigDecimal.ZERO : ratio;
        if (value.signum() < 0) {
            value = BigDecimal.ZERO;
        }
        return value.setScale(4, RM);
    }

    private String buildGoalAlertTitle(SavingsGoal goal, int percent) {
        if (percent >= 100) {
            return "🏆 Goal Achieved!";
        }
        return "🎯 Goal Milestone Reached!";
    }

    private String buildGoalAlertMessage(SavingsGoal goal, int percent) {
        if (percent >= 100) {
            return "Congrats! " + goal.getName() + " is fully achieved!";
        }
        return goal.getName() + " reached " + percent + "% — keep going!";
    }

    private void syncGoalAlerts(Long userId,
                                SavingsGoal goal,
                                BigDecimal beforeRatio,
                                BigDecimal afterRatio) {
        var policy = policyRepo.findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Threshold policy not found for user"));

        syncGoalAlerts(policy, goal, beforeRatio, afterRatio);
    }

    private void syncGoalAlerts(UserGoalThresholdPolicy policy,
                                SavingsGoal goal,
                                BigDecimal beforeRatio,
                                BigDecimal afterRatio) {
        BigDecimal before = beforeRatio == null ? BigDecimal.ZERO : beforeRatio;
        BigDecimal after  = afterRatio == null ? BigDecimal.ZERO : afterRatio;

        List<Integer> thresholdsRaw = policy.getThresholds() == null
            ? List.of()
            : policy.getThresholds();
        List<Integer> thresholds = thresholdsRaw.stream().sorted().toList();
        Set<Integer> thresholdSet = new LinkedHashSet<>(thresholds);
        int policyVersion = policy.getPolicyVersion();

        BigDecimal storedRatio = normaliseRatio(after);

        List<GoalAlert> alerts = new ArrayList<>(alertRepo.findByGoalId(goal.getId()));
        Map<Integer, GoalAlert> activeAlerts = new HashMap<>();

        for (GoalAlert alert : alerts) {
            BigDecimal thresholdRatio = thresholdToRatio(alert.getThresholdPercent());
            boolean shouldRemove =
                alert.getPolicyVersion() != policyVersion
                    || !thresholdSet.contains(alert.getThresholdPercent())
                    || after.compareTo(thresholdRatio) < 0;
            if (shouldRemove) {
                alertRepo.delete(alert);
                continue;
            }

            activeAlerts.put(alert.getThresholdPercent(), alert);

            if (alert.getProgressRatio() == null || alert.getProgressRatio().compareTo(storedRatio) != 0) {
                alert.setProgressRatio(storedRatio);
            }

            String title = buildGoalAlertTitle(goal, alert.getThresholdPercent());
            if (!Objects.equals(alert.getTitle(), title)) {
                alert.setTitle(title);
            }

            String message = buildGoalAlertMessage(goal, alert.getThresholdPercent());
            if (!Objects.equals(alert.getMessage(), message)) {
                alert.setMessage(message);
            }

            if (alert.isDismissed()
                && before.compareTo(thresholdRatio) < 0
                && after.compareTo(thresholdRatio) >= 0) {
                alert.setDismissed(false);
                alert.setDismissedAt(null);
            }
        }

        for (Integer threshold : thresholdSet) {
            BigDecimal thresholdRatio = thresholdToRatio(threshold);
            if (after.compareTo(thresholdRatio) >= 0 && !activeAlerts.containsKey(threshold)) {
                GoalAlert alert = new GoalAlert();
                alert.setUser(goal.getUser());
                alert.setGoal(goal);
                alert.setThresholdPercent(threshold);
                alert.setProgressRatio(storedRatio);
                alert.setPolicyVersion(policyVersion);
                alert.setDismissed(false);
                alert.setDismissedAt(null);
                alert.setTitle(buildGoalAlertTitle(goal, threshold));
                alert.setMessage(buildGoalAlertMessage(goal, threshold));
                alertRepo.save(alert);
            }
        }
    }

    @Transactional
    public List<Integer> getGoalAlertThresholds(long userId) {
        return policyRepo.findByUserId(userId)
            .map(policy -> {
                List<Integer> thresholds = policy.getThresholds() == null
                    ? new ArrayList<>()
                    : new ArrayList<>(policy.getThresholds());
                thresholds.sort(Integer::compareTo);
                return thresholds;
            })
            .orElseGet(() -> new ArrayList<>(List.of(25, 50, 75, 100)));
    }

    @Transactional
    public List<Integer> updateGoalAlertThresholds(long userId, List<Integer> requested) {
        List<Integer> raw = requested == null ? List.of() : requested;

        Set<Integer> dedup = new LinkedHashSet<>();
        for (Integer value : raw) {
            if (value == null) {
                continue;
            }
            if (value < 1 || value > 100) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thresholds must be between 1 and 100.");
            }
            dedup.add(value);
        }

        List<Integer> normalized = new ArrayList<>(dedup);
        normalized.sort(Integer::compareTo);

        UserGoalThresholdPolicy policy = policyRepo.findByUserId(userId)
            .orElseGet(() -> {
                var p = new UserGoalThresholdPolicy();
                p.setUser(userRepo.getReferenceById(userId));
                p.setPolicyVersion(1);
                p.setThresholds(new ArrayList<>());
                return p;
            });

        List<Integer> current = policy.getThresholds() == null
            ? new ArrayList<>()
            : new ArrayList<>(policy.getThresholds());
        current.sort(Integer::compareTo);

        boolean versionBumped = false;

        if (policy.getId() != null && current.equals(normalized)) {
            return current;
        }

        policy.setThresholds(new ArrayList<>(normalized));
        if (policy.getId() != null) {
            policy.setPolicyVersion(policy.getPolicyVersion() + 1);
            versionBumped = true;
        } else if (policy.getPolicyVersion() < 1) {
            policy.setPolicyVersion(1);
        }

        policy = policyRepo.save(policy);

        if (versionBumped) {
            alertRepo.deleteByUserId(userId);
        }

        List<SavingsGoal> goals = goalRepo.findByUserId(userId);
        for (SavingsGoal goal : goals) {
            BigDecimal target = goal.getTargetAmount();
            if (target == null || target.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal contributed = goal.getContributedAmount();
            if (contributed == null) {
                contributed = BigDecimal.ZERO;
            }
            BigDecimal afterRatio = contributed.divide(target, SCALE, RM);
            if (versionBumped && afterRatio.compareTo(BigDecimal.ONE) >= 0) {
                // Completed goals should not recreate historical alerts after a policy update
                continue;
            }
            syncGoalAlerts(policy, goal, BigDecimal.ZERO, afterRatio);
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                notificationService.notifyAlertsChanged(userId);
            }
        });

        List<Integer> result = new ArrayList<>(policy.getThresholds());
        result.sort(Integer::compareTo);
        return result;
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
        syncGoalAlerts(userId, goal, beforeRatio, afterRatio);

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
        syncGoalAlerts(userId, goal, beforeRatio, afterRatio);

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
