package au.edu.sydney.uni.trackerbackend.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notifyTransactionUpdate(Long userId) {
        messagingTemplate.convertAndSendToUser(String.valueOf(userId), "/queue/transactions", 1);
    }

    public void notifySavingGoalsUpdate(Long userId) {
        messagingTemplate.convertAndSendToUser(String.valueOf(userId), "/queue/goals", 1);
    }

    public void notifySavingGoalsAlertsChanged(Long userId) {
        messagingTemplate.convertAndSendToUser(
            String.valueOf(userId),
            "/queue/alerts",
            "alerts:changed"
        );
    }

    public void notifyBudgetsUpdate(Long userId) {
        messagingTemplate.convertAndSendToUser(String.valueOf(userId), "/queue/budgets", 1);
    }
}
