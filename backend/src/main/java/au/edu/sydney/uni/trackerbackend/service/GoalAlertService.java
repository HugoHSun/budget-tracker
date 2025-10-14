package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.controller.SavingsGoalController;
import au.edu.sydney.uni.trackerbackend.repository.GoalAlertRepository;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class GoalAlertService {
    private final GoalAlertRepository alertRepo;
    private final NotificationService notificationService;

    public SavingsGoalController.GoalAlertListRes getVisibleAlertsWithCount(long userId) {
        // visible = not dismissed
        var alerts = alertRepo.findByUserIdAndDismissedOrderByCreatedAtDesc(userId, false);
        var count  = alertRepo.countByUserIdAndDismissed(userId, false);

        var items = alerts.stream()
            .map(a -> new SavingsGoalController.GoalAlertMsg(a.getId(), a.getTitle(), a.getMessage(), a.getCreatedAt()))
            .toList();

        return new SavingsGoalController.GoalAlertListRes(count, items);
    }

    @Transactional
    public void dismissAlert(long userId, long alertId) {
        int updated = alertRepo.dismissByIdAndUserId(alertId, userId, Instant.now());

        if (updated == 0) {
            // Not updated → either not found/owned OR already dismissed.
            boolean exists = alertRepo.existsByIdAndUserId(alertId, userId);
            if (!exists) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found");
            }
            // else: already dismissed → idempotent success
        }

        // After-commit WS fan-out so other tabs/devices refresh
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                notificationService.notifySavingGoalsAlertsChanged(userId);
            }
        });
    }
}
