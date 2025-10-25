package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.model.BudgetAlert;
import au.edu.sydney.uni.trackerbackend.model.MonthlyBudget;
import au.edu.sydney.uni.trackerbackend.repository.BudgetAlertRepository;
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

class BudgetAlertServiceTest {
    @Test
    void testGetVisibleAlertsWithCount_Empty() {
        when(alertRepo.findByBudgetUserIdAndDismissedFalseAndTriggeredAtNotNullOrderByTriggeredAtDesc(anyLong())).thenReturn(java.util.List.of());
        when(alertRepo.countByBudgetUserIdAndDismissedFalseAndTriggeredAtNotNull(anyLong())).thenReturn(0L);
        var res = budgetAlertService.getVisibleAlertsWithCount(1L);
        assertEquals(0, res.count());
        assertTrue(res.items().isEmpty());
    }

    @Test
    void testDismissAlert_ZeroInputs() {
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () ->
            budgetAlertService.dismissAlert(0L, 0L));
    }
    @Mock
    private BudgetAlertRepository alertRepo;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private BudgetAlertService budgetAlertService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testServiceNotNull() {
        assertNotNull(budgetAlertService);
    }

    @Test
    void testGetVisibleAlertsWithCount() {
        BudgetAlert alert = mock(BudgetAlert.class);
        MonthlyBudget budget = mock(MonthlyBudget.class);
        when(alert.getBudget()).thenReturn(budget);
        when(budget.getCategory()).thenReturn(null);
        when(budget.getId()).thenReturn(1L);
        when(alert.getId()).thenReturn(2L);
        when(alert.getTitle()).thenReturn("title");
        when(alert.getMessage()).thenReturn("msg");
        when(alert.getThresholdPercent()).thenReturn(50);
        when(budget.getPlannedAmount()).thenReturn(java.math.BigDecimal.TEN);
        when(alert.getTriggeredAmount()).thenReturn(java.math.BigDecimal.ONE);
        when(alert.getLatestRatio()).thenReturn(java.math.BigDecimal.ZERO);
        when(budget.getYearMonth()).thenReturn(java.time.YearMonth.of(2024, 5));
        when(alert.getTriggeredAt()).thenReturn(java.time.Instant.now());
        when(alertRepo.findByBudgetUserIdAndDismissedFalseAndTriggeredAtNotNullOrderByTriggeredAtDesc(anyLong()))
                .thenReturn(java.util.List.of(alert));
        when(alertRepo.countByBudgetUserIdAndDismissedFalseAndTriggeredAtNotNull(anyLong())).thenReturn(1L);
        var res = budgetAlertService.getVisibleAlertsWithCount(1L);
        assertEquals(1, res.count());
        assertEquals(1, res.items().size());
    }

    @Test
    void testDismissAlert_Success() {
        when(alertRepo.dismissByIdAndUserId(anyLong(), anyLong())).thenReturn(1);
        try (org.mockito.MockedStatic<org.springframework.transaction.support.TransactionSynchronizationManager> mockTx = org.mockito.Mockito
                .mockStatic(org.springframework.transaction.support.TransactionSynchronizationManager.class)) {
            budgetAlertService.dismissAlert(1L, 2L);
            mockTx.verify(() -> org.springframework.transaction.support.TransactionSynchronizationManager
                    .registerSynchronization(any()));
        }
    }

    @Test
    void testDismissAlert_AlreadyDismissed() {
        when(alertRepo.dismissByIdAndUserId(anyLong(), anyLong())).thenReturn(0);
        when(alertRepo.existsByIdAndBudgetUserId(anyLong(), anyLong())).thenReturn(true);
        try (org.mockito.MockedStatic<org.springframework.transaction.support.TransactionSynchronizationManager> mockTx = org.mockito.Mockito
                .mockStatic(org.springframework.transaction.support.TransactionSynchronizationManager.class)) {
            budgetAlertService.dismissAlert(1L, 2L);
            mockTx.verify(() -> org.springframework.transaction.support.TransactionSynchronizationManager
                    .registerSynchronization(any()));
        }
    }

    @Test
    void testDismissAlert_NotFound() {
        when(alertRepo.dismissByIdAndUserId(anyLong(), anyLong())).thenReturn(0);
        when(alertRepo.existsByIdAndBudgetUserId(anyLong(), anyLong())).thenReturn(false);
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> budgetAlertService.dismissAlert(1L, 2L));
    }
}
