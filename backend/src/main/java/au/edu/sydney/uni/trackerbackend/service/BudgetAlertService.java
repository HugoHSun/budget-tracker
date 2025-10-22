package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.controller.BudgetAlertController;
import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.model.BudgetAlert;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.model.MonthlyBudget;
import au.edu.sydney.uni.trackerbackend.repository.BudgetAlertRepository;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetAlertService {

    private final BudgetAlertRepository alertRepo;
    private final NotificationService notificationService;

    public BudgetAlertController.BudgetAlertListRes getVisibleAlertsWithCount(long userId) {
        List<BudgetAlert> alerts = alertRepo.findByBudgetUserIdAndDismissedFalseAndTriggeredAtNotNullOrderByTriggeredAtDesc(userId);
        long count = alertRepo.countByBudgetUserIdAndDismissedFalseAndTriggeredAtNotNull(userId);
        var items = alerts.stream()
            .map(this::toMsg)
            .toList();
        return new BudgetAlertController.BudgetAlertListRes(count, items);
    }

    private BudgetAlertController.BudgetAlertMsg toMsg(BudgetAlert alert) {
        MonthlyBudget budget = alert.getBudget();
        boolean totalBudget = budget.getCategory() == null;
        CategoryRes categoryRes = totalBudget ? null : categoryRes(budget.getCategory());
        return new BudgetAlertController.BudgetAlertMsg(
            alert.getId(),
            budget.getId(),
            alert.getTitle(),
            alert.getMessage(),
            alert.getThresholdPercent(),
            budget.getPlannedAmount(),
            alert.getTriggeredAmount(),
            alert.getLatestRatio(),
            budget.getYearMonth(),
            totalBudget,
            categoryRes,
            alert.getTriggeredAt()
        );
    }

    private CategoryRes categoryRes(Category category) {
        return new CategoryRes(
            category.getId(),
            category.getName(),
            category.getIcon(),
            category.getUser() == null,
            category.isActive()
        );
    }

    @Transactional
    public void dismissAlert(long userId, long alertId) {
        int updated = alertRepo.dismissByIdAndUserId(alertId, userId);

        if (updated == 0) {
            boolean exists = alertRepo.existsByIdAndBudgetUserId(alertId, userId);
            if (!exists) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found");
            }
            // Already dismissed → treat as success.
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                notificationService.notifyAlertsChanged(userId);
            }
        });
    }
}
