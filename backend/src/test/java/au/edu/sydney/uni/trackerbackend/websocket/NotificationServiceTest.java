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
        // given
        Long userId = 1L;

        // when
        notificationService.notifyTransactionUpdate(userId);

        // Then
        verify(messagingTemplate).convertAndSendToUser(
                String.valueOf(userId),
                "/queue/transactions",
                1);
    }

    @Test
    void testNotifyTransactionUpdateWithDifferentUserId() {
        // given
        Long userId = 42L;

        // when
        notificationService.notifyTransactionUpdate(userId);

        // then
        verify(messagingTemplate).convertAndSendToUser(
                "42",
                "/queue/transactions",
                1);
    }

    @Test
    void testNotifySavingGoalsUpdate() {
        // given
        Long userId = 1L;

        // when
        notificationService.notifySavingGoalsUpdate(userId);

        // then
        verify(messagingTemplate).convertAndSendToUser(
                String.valueOf(userId),
                "/queue/goals",
                1);
    }

    @Test
    void testNotifySavingGoalsUpdateWithDifferentUserId() {
        // given
        Long userId = 99L;

        // when
        notificationService.notifySavingGoalsUpdate(userId);

        // then
        verify(messagingTemplate).convertAndSendToUser(
                "99",
                "/queue/goals",
                1);
    }

    @Test
    void testMultipleNotifications() {
        // given
        Long userId1 = 1L;
        Long userId2 = 2L;

        // when
        notificationService.notifyTransactionUpdate(userId1);
        notificationService.notifySavingGoalsUpdate(userId2);
        notificationService.notifyTransactionUpdate(userId2);

        // then
        verify(messagingTemplate).convertAndSendToUser("1", "/queue/transactions", 1);
        verify(messagingTemplate).convertAndSendToUser("2", "/queue/goals", 1);
        verify(messagingTemplate).convertAndSendToUser("2", "/queue/transactions", 1);
        verifyNoMoreInteractions(messagingTemplate);
    }

    @Test
    void testNotificationServiceConstructor() {
        // given
        SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);

        // when
        NotificationService service = new NotificationService(template);

        // then
        assertNotNull(service);
    }

    private void assertNotNull(NotificationService service) {
        // assertion to check service is not null
        if (service == null) {
            throw new AssertionError("Service should not be null");
        }
    }
}