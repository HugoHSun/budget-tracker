package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.model.GoalAlert;
import au.edu.sydney.uni.trackerbackend.repository.GoalAlertRepository;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

class GoalAlertServiceTest {
    @Mock
    private GoalAlertRepository alertRepo;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private GoalAlertService goalAlertService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testServiceNotNull() {
        assertNotNull(goalAlertService);
    }

    @Test
    void testGetVisibleAlertsWithCount() {
        var alert = mock(au.edu.sydney.uni.trackerbackend.model.GoalAlert.class);
        when(alertRepo.findByUserIdAndDismissedOrderByCreatedAtDesc(anyLong(), eq(false)))
                .thenReturn(java.util.List.of(alert));
        when(alertRepo.countByUserIdAndDismissed(anyLong(), eq(false))).thenReturn(1L);
        when(alert.getId()).thenReturn(1L);
        when(alert.getTitle()).thenReturn("title");
        when(alert.getMessage()).thenReturn("msg");
        when(alert.getCreatedAt()).thenReturn(java.time.Instant.now());
        var res = goalAlertService.getVisibleAlertsWithCount(1L);
        assertEquals(1, res.count());
        assertEquals(1, res.items().size());
    }

    @Test
    void testDismissAlert_Success() {
        when(alertRepo.dismissByIdAndUserId(anyLong(), anyLong(), any())).thenReturn(1);
        try (org.mockito.MockedStatic<org.springframework.transaction.support.TransactionSynchronizationManager> mockTx = org.mockito.Mockito
                .mockStatic(org.springframework.transaction.support.TransactionSynchronizationManager.class)) {
            goalAlertService.dismissAlert(1L, 2L);
            mockTx.verify(() -> org.springframework.transaction.support.TransactionSynchronizationManager
                    .registerSynchronization(any()));
        }
    }

    @Test
    void testDismissAlert_AlreadyDismissed() {
        when(alertRepo.dismissByIdAndUserId(anyLong(), anyLong(), any())).thenReturn(0);
        when(alertRepo.existsByIdAndUserId(anyLong(), anyLong())).thenReturn(true);
        try (org.mockito.MockedStatic<org.springframework.transaction.support.TransactionSynchronizationManager> mockTx = org.mockito.Mockito
                .mockStatic(org.springframework.transaction.support.TransactionSynchronizationManager.class)) {
            goalAlertService.dismissAlert(1L, 2L);
            mockTx.verify(() -> org.springframework.transaction.support.TransactionSynchronizationManager
                    .registerSynchronization(any()));
        }
    }

    @Test
    void testDismissAlert_NotFound() {
        when(alertRepo.dismissByIdAndUserId(anyLong(), anyLong(), any())).thenReturn(0);
        when(alertRepo.existsByIdAndUserId(anyLong(), anyLong())).thenReturn(false);
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> goalAlertService.dismissAlert(1L, 2L));
    }
}
