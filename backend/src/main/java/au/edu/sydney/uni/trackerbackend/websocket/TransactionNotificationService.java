package au.edu.sydney.uni.trackerbackend.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import au.edu.sydney.uni.trackerbackend.model.Transaction;

import java.lang.System;

@Service
public class TransactionNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public TransactionNotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notifyTransactionUpdate(Long userId) {
        System.out.println(String.format("Send notification to %d", userId));
        messagingTemplate.convertAndSendToUser(String.valueOf(userId), "/queue/transactions", 1);
    }
}
