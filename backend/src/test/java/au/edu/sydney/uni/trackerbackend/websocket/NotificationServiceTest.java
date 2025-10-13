package au.edu.sydney.uni.trackerbackend.websocket;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void testNotifyTransactionUpdate() {
        // Given
        Long userId = 1L;

        // When
        notificationService.notifyTransactionUpdate(userId);

        // Then
        verify(messagingTemplate).convertAndSendToUser(
                String.valueOf(userId),
                "/queue/transactions",
                1);
    }

    @Test
    void testNotifyTransactionUpdateWithDifferentUserId() {
        // Given
        Long userId = 42L;

        // When
        notificationService.notifyTransactionUpdate(userId);

        // Then
        verify(messagingTemplate).convertAndSendToUser(
                "42",
                "/queue/transactions",
                1);
    }

    @Test
    void testNotifySavingGoalsUpdate() {
        // Given
        Long userId = 1L;

        // When
        notificationService.notifySavingGoalsUpdate(userId);

        // Then
        verify(messagingTemplate).convertAndSendToUser(
                String.valueOf(userId),
                "/queue/goals",
                1);
    }

    @Test
    void testNotifySavingGoalsUpdateWithDifferentUserId() {
        // Given
        Long userId = 99L;

        // When
        notificationService.notifySavingGoalsUpdate(userId);

        // Then
        verify(messagingTemplate).convertAndSendToUser(
                "99",
                "/queue/goals",
                1);
    }

    @Test
    void testMultipleNotifications() {
        // Given
        Long userId1 = 1L;
        Long userId2 = 2L;

        // When
        notificationService.notifyTransactionUpdate(userId1);
        notificationService.notifySavingGoalsUpdate(userId2);
        notificationService.notifyTransactionUpdate(userId2);

        // Then
        verify(messagingTemplate).convertAndSendToUser("1", "/queue/transactions", 1);
        verify(messagingTemplate).convertAndSendToUser("2", "/queue/goals", 1);
        verify(messagingTemplate).convertAndSendToUser("2", "/queue/transactions", 1);
        verifyNoMoreInteractions(messagingTemplate);
    }

    @Test
    void testNotificationServiceConstructor() {
        // Given
        SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);

        // When
        NotificationService service = new NotificationService(template);

        // Then
        assertNotNull(service);
    }

    private void assertNotNull(NotificationService service) {
        // Simple assertion helper
        if (service == null) {
            throw new AssertionError("Service should not be null");
        }
    }
}