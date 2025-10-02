package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.errors.NegativeAmountException;
import au.edu.sydney.uni.trackerbackend.errors.SavingsGoalEndDateException;
import au.edu.sydney.uni.trackerbackend.model.SavingsGoal;
import au.edu.sydney.uni.trackerbackend.repository.SavingsGoalRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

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
            throw new NegativeAmountException("Target amount must be at least $1");
        }

        if (endDate != null) {
            LocalDate today = LocalDate.now();
            if (!endDate.isAfter(today)) {
                throw new SavingsGoalEndDateException("End date for savings goal must be in the future");
            }
        }

        SavingsGoal savingsGoal = new SavingsGoal();
        savingsGoal.setUser(userRepo.getReferenceById(userId));
        savingsGoal.setName(name);
        savingsGoal.setDescription(description);
        savingsGoal.setTargetAmount(targetAmount);
        if (endDate != null) {
            savingsGoal.setEndDate(endDate);
        }

        savingsGoal = goalRepo.save(savingsGoal);

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifySavingGoalsUpdate(userId);
                }
            }
        );

        SavingsGoalRes res = toRes(savingsGoal);
        return res;
    }
}
