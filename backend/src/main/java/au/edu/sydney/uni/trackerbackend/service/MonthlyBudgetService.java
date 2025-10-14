package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.BudgetRecordRes;
import au.edu.sydney.uni.trackerbackend.dto.CategoryBudgetRes;
import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.dto.TotalBudgetRes;
import au.edu.sydney.uni.trackerbackend.dto.MonthlyBudgetRes;
import au.edu.sydney.uni.trackerbackend.model.BudgetAlert;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.model.MonthlyBudget;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.repository.MonthlyBudgetRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.service.CategoryService;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class MonthlyBudgetService {
    private final MonthlyBudgetRepository budgetRepo;
    private final CategoryRepository categoryRepo;
    private final UserRepository userRepo;
    private final CategoryService categoryService;
    private final NotificationService notificationService;

    public List<Integer> getBudgetAlertThresholds(MonthlyBudget budget) {
        List<Integer> alerts = new ArrayList<Integer>();
        for (BudgetAlert budgetAlert:budget.getAlerts()) {
            if (budgetAlert.isDismissed()) {
                continue;
            }
            alerts.add(budgetAlert.getThresholdPercent());
        }

        return alerts;
    }

    private MonthlyBudgetRes toRes(YearMonth yearMonth, MonthlyBudget totalBudget, List<MonthlyBudget> categoryBudgets) {
        TotalBudgetRes totalBudgetRes;
        List<CategoryBudgetRes> categoryBudgetResList = new ArrayList<CategoryBudgetRes>();

        if (totalBudget == null) {
            totalBudgetRes = null;
        } else {
            totalBudgetRes = new TotalBudgetRes(
                totalBudget.getId(),
                totalBudget.getPlannedAmount(),
                getBudgetAlertThresholds(totalBudget)
            );
        }

        for (MonthlyBudget budget : categoryBudgets) {
            CategoryBudgetRes res = new CategoryBudgetRes(
                budget.getId(),
                categoryRes(budget.getCategory()),
                budget.getPlannedAmount(),
                getBudgetAlertThresholds(budget)
            );
            categoryBudgetResList.add(res);
        }

        return new MonthlyBudgetRes(
            totalBudgetRes,
            yearMonth,
            categoryBudgetResList
        );
    }

    private CategoryRes categoryRes(Category c) {
        return new CategoryRes(
            c.getId(),
            c.getName(),
            c.getIcon(),
            c.getUser() == null
        );
    }

    private void syncBudgetAlerts(MonthlyBudget budget, List<Integer> alertThresholds) {
        if (alertThresholds == null) {
            alertThresholds = List.of();
        }
        final List<Integer> thresholds = alertThresholds;
        // Remove alerts that are no longer in the request
        budget.getAlerts().removeIf(alert -> !thresholds.contains(alert.getThresholdPercent()));

        // Add new alerts that don't already exist
        Set<Integer> existingThresholds = budget.getAlerts()
            .stream()
            .map(BudgetAlert::getThresholdPercent)
            .collect(Collectors.toSet());

        for (Integer threshold : thresholds) {
            if (!existingThresholds.contains(threshold)) {
                BudgetAlert newAlert = new BudgetAlert();
                newAlert.setBudget(budget);
                newAlert.setThresholdPercent(threshold);
                budget.getAlerts().add(newAlert);
            }
        }
    }

    @Transactional
    public List<MonthlyBudgetRes> getAllBudgets(Long userId) {
        List<MonthlyBudgetRes> allMonthlyBudgets = new ArrayList<MonthlyBudgetRes>();
        List<YearMonth> userDistinctYearMonthList = budgetRepo.findDistinctYearMonthByUserId(userId);
        for (YearMonth yearMonth : userDistinctYearMonthList) {

            MonthlyBudget totalBudget;
            var existingTotalBudget = budgetRepo.findByUserIdAndYearMonthAndCategoryIsNull(userId, yearMonth);
            if (existingTotalBudget.isPresent()) {
                totalBudget = existingTotalBudget.get();
            } else {
                totalBudget = null;
            }

            List<MonthlyBudget> categoryBudgets = budgetRepo.findByUserIdAndYearMonthAndCategoryIsNotNull(userId, yearMonth);

            allMonthlyBudgets.add(toRes(yearMonth, totalBudget, categoryBudgets));
        }
        return allMonthlyBudgets;
    }

    /**
     * Checks if a budget already exists for the given unique combination.
     *
     * @param userId The ID of the user.
     * @param yearMonthString The year and month string (e.g., "2025-10").
     * @param categoryId The ID of the category.
     * @return An Optional<MonthlyBudget> containing the existing budget if found.
     */
    @Transactional
    public MonthlyBudget checkExistingBudget(Long userId, String yearMonthString, Long categoryId) {
        YearMonth yearMonth = YearMonth.parse(yearMonthString);
        Optional<MonthlyBudget> existingBudget = budgetRepo.findByUserIdAndYearMonthAndCategoryId(userId, yearMonth, categoryId);

        if (existingBudget.isPresent()) {
            return existingBudget.get();
        } else {
            return null;
        }
    }

    @Transactional
    public BudgetRecordRes createMonthlyBudget(Long userId, Long categoryId, BigDecimal plannedAmount, YearMonth yearMonth, List<Integer> alerts) {
        if (plannedAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Planned amount must be zero or positive");
        }

        MonthlyBudget monthlyBudget = new MonthlyBudget();
        monthlyBudget.setUser(userRepo.getReferenceById(userId));
        monthlyBudget.setYearMonth(yearMonth);
        if (categoryId != null) {
            monthlyBudget.setCategory(categoryRepo.getReferenceById(categoryId));
        }
        monthlyBudget.setPlannedAmount(plannedAmount);

        // sync alerts before saving
        syncBudgetAlerts(monthlyBudget, alerts);

        monthlyBudget = budgetRepo.save(monthlyBudget);

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifyBudgetsUpdate(userId);
                }
            }
        );

        return new BudgetRecordRes(
          monthlyBudget.getId(),
          monthlyBudget.getYearMonth(),
          monthlyBudget.getCategory() == null ? null : categoryRes(monthlyBudget.getCategory()),
          monthlyBudget.getPlannedAmount()
        );
    }

    @Transactional
    public BudgetRecordRes updateMonthlyBudget(Long userId, Long id, YearMonth yearMonth, Long categoryId, BigDecimal plannedAmount, List<Integer> alerts) {
        if (plannedAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Planned amount must be zero or positive");
        }

        MonthlyBudget monthlyBudget = budgetRepo.findByUserIdAndId(userId, id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Monthly budget not found"));
        monthlyBudget.setYearMonth(yearMonth);
        if (categoryId == null && monthlyBudget.getCategory() != null) {
            monthlyBudget.setCategory(null);
        } else if (categoryId != null){
            monthlyBudget.setCategory(categoryRepo.getReferenceById(categoryId));
        }
        monthlyBudget.setPlannedAmount(plannedAmount);

        // sync alerts list
        syncBudgetAlerts(monthlyBudget, alerts);

        monthlyBudget = budgetRepo.save(monthlyBudget);

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifyBudgetsUpdate(userId);
                }
            }
        );

        return new BudgetRecordRes(
            monthlyBudget.getId(),
            monthlyBudget.getYearMonth(),
            monthlyBudget.getCategory() == null ? null : categoryRes(monthlyBudget.getCategory()),
            monthlyBudget.getPlannedAmount()
        );
    }

    @Transactional
    public void deleteBudget(Long userId, Long id) {
        MonthlyBudget budget = budgetRepo.findByUserIdAndId(userId, id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Monthly budget not found"));
        budgetRepo.delete(budget);
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifyBudgetsUpdate(userId);
                }
            }
        );
    }
}
