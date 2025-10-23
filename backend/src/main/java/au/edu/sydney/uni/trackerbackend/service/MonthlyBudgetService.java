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
import au.edu.sydney.uni.trackerbackend.repository.TransactionRepository;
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
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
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
    private final TransactionRepository transactionRepo;
    private final NotificationService notificationService;

    public List<Integer> getBudgetAlertThresholds(MonthlyBudget budget) {
        List<Integer> alerts = new ArrayList<Integer>();
        for (BudgetAlert budgetAlert:budget.getAlerts()) {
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
            c.getUser() == null,
            c.isActive()
        );
    }

    private boolean syncBudgetAlerts(MonthlyBudget budget, List<Integer> alertThresholds) {
        if (alertThresholds == null) {
            alertThresholds = List.of();
        }
        final List<Integer> thresholds = alertThresholds;
        boolean changed = false;
        // Remove alerts that are no longer in the request
        if (budget.getAlerts().removeIf(alert -> !thresholds.contains(alert.getThresholdPercent()))) {
            changed = true;
        }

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
                changed = true;
            }
        }
        return changed;
    }

    private BigDecimal calculateUtilisation(BigDecimal spent, BigDecimal plannedAmount) {
        if (plannedAmount == null || plannedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return spent != null && spent.compareTo(BigDecimal.ZERO) > 0
                ? BigDecimal.ONE
                : BigDecimal.ZERO;
        }
        return spent.divide(plannedAmount, 4, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateSpentAmount(MonthlyBudget budget) {
        Long userId = budget.getUser().getId();
        YearMonth yearMonth = budget.getYearMonth();
        if (budget.getCategory() == null) {
            return transactionRepo.sumByUserAndMonth(userId, yearMonth);
        }
        return transactionRepo.sumByUserAndCategoryAndMonth(userId, budget.getCategory().getId(), yearMonth);
    }

    private boolean refreshBudgetAlerts(MonthlyBudget budget) {
        BigDecimal spent = calculateSpentAmount(budget);
        if (spent == null) {
            spent = BigDecimal.ZERO;
        }
        BigDecimal utilisation = calculateUtilisation(spent, budget.getPlannedAmount());
        boolean changed = false;

        for (BudgetAlert alert : budget.getAlerts()) {
            BigDecimal previousRatio = alert.getLatestRatio();
            if (previousRatio == null || previousRatio.compareTo(utilisation) != 0) {
                alert.setLatestRatio(utilisation);
                changed = true;
            }

            BigDecimal thresholdRatio = BigDecimal.valueOf(alert.getThresholdPercent()).movePointLeft(2);

            if (utilisation.compareTo(thresholdRatio) >= 0) {
                changed |= updateTriggeredState(budget, alert, spent, utilisation);
            } else {
                changed |= resetAlert(alert);
            }
        }

        return changed;
    }

    private boolean updateTriggeredState(MonthlyBudget budget, BudgetAlert alert, BigDecimal spent, BigDecimal utilisation) {
        boolean changed = false;

        if (alert.getTriggeredAmount() == null || alert.getTriggeredAmount().compareTo(spent) != 0) {
            alert.setTriggeredAmount(spent);
            changed = true;
        }
        if (!alert.isDismissed() && alert.getTriggeredAt() == null) {
            alert.setTriggeredAt(Instant.now());
            changed = true;
        }

        String title = buildAlertTitle(budget, alert.getThresholdPercent());
        String message = buildAlertMessage(budget, spent, utilisation, alert.getThresholdPercent());

        if (!Objects.equals(alert.getTitle(), title)) {
            alert.setTitle(title);
            changed = true;
        }

        if (!Objects.equals(alert.getMessage(), message)) {
            alert.setMessage(message);
            changed = true;
        }

        return changed;
    }

    private boolean resetAlert(BudgetAlert alert) {
        boolean changed = false;
        if (alert.getTriggeredAt() != null || alert.getTriggeredAmount() != null) {
            alert.setTriggeredAt(null);
            alert.setTriggeredAmount(null);
            changed = true;
        }
        if (alert.getTitle() != null || alert.getMessage() != null) {
            alert.setTitle(null);
            alert.setMessage(null);
            changed = true;
        }
        if (alert.isDismissed()) {
            alert.setDismissed(false);
            changed = true;
        }
        return changed;
    }

    private String buildAlertTitle(MonthlyBudget budget, int thresholdPercent) {
        String budgetName = budget.getCategory() == null
            ? "Total budget"
            : budget.getCategory().getName() + " budget";
        return budgetName + " reached " + thresholdPercent + "%";
    }

    private String buildAlertMessage(MonthlyBudget budget, BigDecimal spent, BigDecimal utilisation, int thresholdPercent) {
        String monthLabel = budget.getYearMonth()
            .getMonth()
            .getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + budget.getYearMonth().getYear();

        String budgetName = budget.getCategory() == null
            ? "total budget"
            : budget.getCategory().getName() + " budget";

        BigDecimal planned = budget.getPlannedAmount() == null ? BigDecimal.ZERO : budget.getPlannedAmount();
        BigDecimal percent = utilisation.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP);

        return String.format(
            "You have spent %s of %s (%s%%) for your %s %s (threshold %d%%).",
            formatAmount(spent),
            formatAmount(planned),
            percent.toPlainString(),
            monthLabel,
            budgetName,
            thresholdPercent
        );
    }

    private String formatAmount(BigDecimal value) {
        if (value == null) {
            return "0.00";
        }
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private boolean refreshBudgetAlertsForBudget(Long userId, YearMonth yearMonth, Long categoryId) {
        Optional<MonthlyBudget> budgetOpt = categoryId == null
            ? budgetRepo.findByUserIdAndYearMonthAndCategoryIsNull(userId, yearMonth)
            : budgetRepo.findByUserIdAndYearMonthAndCategoryId(userId, yearMonth, categoryId);

        if (budgetOpt.isEmpty()) {
            return false;
        }

        MonthlyBudget budget = budgetOpt.get();
        boolean changed = refreshBudgetAlerts(budget);
        if (changed) {
            budgetRepo.save(budget);
        }
        return changed;
    }

    @Transactional
    public boolean refreshBudgetAlertsForTransaction(Long userId, LocalDate date, Long categoryId) {
        YearMonth targetMonth = YearMonth.from(date);
        boolean changed = refreshBudgetAlertsForBudget(userId, targetMonth, null);
        if (categoryId != null) {
            changed |= refreshBudgetAlertsForBudget(userId, targetMonth, categoryId);
        }
        return changed;
    }

    @Transactional
    public List<MonthlyBudgetRes> getAllBudgets(Long userId) {
        List<MonthlyBudgetRes> allMonthlyBudgets = new ArrayList<MonthlyBudgetRes>();
        List<YearMonth> userDistinctYearMonthList = budgetRepo.findDistinctYearMonthByUserId(userId);
        for (YearMonth yearMonth : userDistinctYearMonthList) {

            MonthlyBudget totalBudget;

            //Get total budget
            var existingTotalBudget = budgetRepo.findByUserIdAndYearMonthAndCategoryIsNull(userId, yearMonth);
            if (existingTotalBudget.isPresent()) {
                totalBudget = existingTotalBudget.get();
            } else {
                totalBudget = null;
            }

            //Get category budgets with active budgets
            List<MonthlyBudget> categoryBudgets = budgetRepo.findByUserIdAndYearMonthAndActiveCategory(userId, yearMonth);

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
        boolean thresholdsChanged = syncBudgetAlerts(monthlyBudget, alerts);

        boolean alertsChanged = refreshBudgetAlerts(monthlyBudget) || thresholdsChanged;

        monthlyBudget = budgetRepo.save(monthlyBudget);

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifyBudgetsUpdate(userId);
                    if (alertsChanged) {
                        notificationService.notifyAlertsChanged(userId);
                    }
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
        boolean thresholdsChanged = syncBudgetAlerts(monthlyBudget, alerts);

        boolean alertsChanged = refreshBudgetAlerts(monthlyBudget) || thresholdsChanged;

        monthlyBudget = budgetRepo.save(monthlyBudget);

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifyBudgetsUpdate(userId);
                    if (alertsChanged) {
                        notificationService.notifyAlertsChanged(userId);
                    }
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
                    notificationService.notifyAlertsChanged(userId);
                }
            }
        );
    }
}
