package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.model.SavingsGoal;
import au.edu.sydney.uni.trackerbackend.repository.SavingsGoalRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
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
        List<SavingsGoal> goalsList = goalRepo.findByUser(userRepo.findById(userId));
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
    public SavingsGoalRes updateSavingsGoal(Long userId, Long goalId, String name, String description, BigDecimal targetAmount, LocalDate endDate) {
        if (targetAmount.compareTo(BigDecimal.ONE) <= 0) {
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
        goal.setName(name.trim());
        goal.setDescription(description.trim());
        goal.setTargetAmount(targetAmount);
        goal.setEndDate(endDate);

        goal = goalRepo.save(goal);
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifySavingGoalsUpdate(userId);
                }
            }
        );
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
                }
            }
        );
    }

    @Transactional
    public SavingsGoalRes contributeSavingsGoal(Long userId, Long goalId, BigDecimal amountToContribute){
        System.out.println(String.format("CONTRIBUTE GOAL %s %s - %.2f", userId, goalId, amountToContribute));
        if (amountToContribute.compareTo(BigDecimal.ONE) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount to contribute must be at least $1");
        }
        SavingsGoal goal = goalRepo.findByUserIdAndId(userId, goalId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Savings goal not found"));
        System.out.println("CONTRIBUTE GOAL _ ABLE TO FIND GOAL");
        System.out.println(goal);
        BigDecimal newContributedAmount = goal.getContributedAmount().add(amountToContribute);
        System.out.printf("UPDATE TO %.2f%n", newContributedAmount);
        goal.setContributedAmount(newContributedAmount);
        goal = goalRepo.save(goal);
        System.out.println("CONTRIBUTE GOAL - UPDATED");
        System.out.println(goal);
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifySavingGoalsUpdate(userId);
                }
            }
        );
        return toRes(goal);
    }
}
