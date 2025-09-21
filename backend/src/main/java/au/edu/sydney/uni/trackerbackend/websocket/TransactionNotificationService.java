package au.edu.sydney.uni.trackerbackend.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import au.edu.sydney.uni.trackerbackend.model.Transaction;

@Service
public class TransactionNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public TransactionNotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notifyTransactionUpdate() {
        messagingTemplate.convertAndSend("/topic/transactions", 1);
    }
}
