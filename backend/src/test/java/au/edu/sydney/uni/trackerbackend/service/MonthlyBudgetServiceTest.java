
package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.model.User;

import au.edu.sydney.uni.trackerbackend.model.BudgetAlert;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.model.MonthlyBudget;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.repository.MonthlyBudgetRepository;
import au.edu.sydney.uni.trackerbackend.repository.TransactionRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.mockito.MockedStatic;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MonthlyBudgetServiceTest {
    // --- Coverage Boost: TransactionSynchronization and edge cases ---

    @Test
    void testCreateMonthlyBudget_TransactionSynchronization() {
        MonthlyBudget budget = new MonthlyBudget();
        try {
            var idField = budget.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(budget, 1L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        budget.setYearMonth(java.time.YearMonth.of(2024, 5));
        budget.setPlannedAmount(new BigDecimal("100.00"));
        when(userRepo.getReferenceById(anyLong())).thenReturn(mock(au.edu.sydney.uni.trackerbackend.model.User.class));
        when(categoryRepo.getReferenceById(anyLong())).thenReturn(mock(Category.class));
        when(budgetRepo.save(any())).thenReturn(budget);
        try (MockedStatic<TransactionSynchronizationManager> mockTx = mockStatic(
                TransactionSynchronizationManager.class)) {
            mockTx.when(TransactionSynchronizationManager::isSynchronizationActive).thenReturn(true);
            mockTx.when(() -> TransactionSynchronizationManager.registerSynchronization(any()))
                    .thenAnswer(invocation -> {
                        Object sync = invocation.getArgument(0);
                        try {
                            sync.getClass().getMethod("afterCommit").invoke(sync);
                            sync.getClass().getMethod("afterCompletion", int.class).invoke(sync, 0);
                        } catch (Exception ignored) {
                        }
                        return null;
                    });
            var res = monthlyBudgetService.createMonthlyBudget(1L, 2L, new BigDecimal("100.00"),
                    java.time.YearMonth.of(2024, 5), List.of(10, 20));
            assertNotNull(res);
        }
    }

    @Test
    void testUpdateMonthlyBudget_TransactionSynchronization() {
        MonthlyBudget budget = mock(MonthlyBudget.class);
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(budget.getUser()).thenReturn(user);
        when(budget.getYearMonth()).thenReturn(java.time.YearMonth.of(2024, 5));
        when(budget.getCategory()).thenReturn(null);
        when(budget.getPlannedAmount()).thenReturn(new BigDecimal("100.00"));
        List<BudgetAlert> alerts = new java.util.ArrayList<>();
        BudgetAlert alert = new BudgetAlert();
        alert.setThresholdPercent(50);
        alerts.add(alert);
        when(budget.getAlerts()).thenReturn(alerts);
        when(budgetRepo.findByUserIdAndId(anyLong(), anyLong())).thenReturn(Optional.of(budget));
        when(categoryRepo.getReferenceById(anyLong())).thenReturn(mock(Category.class));
        when(budgetRepo.save(any())).thenReturn(budget);
        try (MockedStatic<TransactionSynchronizationManager> mockTx = mockStatic(
                TransactionSynchronizationManager.class)) {
            mockTx.when(TransactionSynchronizationManager::isSynchronizationActive).thenReturn(true);
            mockTx.when(() -> TransactionSynchronizationManager.registerSynchronization(any()))
                    .thenAnswer(invocation -> {
                        Object sync = invocation.getArgument(0);
                        try {
                            sync.getClass().getMethod("afterCommit").invoke(sync);
                            sync.getClass().getMethod("afterCompletion", int.class).invoke(sync, 0);
                        } catch (Exception ignored) {
                        }
                        return null;
                    });
            var res = monthlyBudgetService.updateMonthlyBudget(1L, 1L, java.time.YearMonth.of(2024, 5), 2L,
                    new BigDecimal("100.00"), List.of(10));
            assertNotNull(res);
        }
    }

    @Test
    void testDeleteBudget_TransactionSynchronization() {
        MonthlyBudget budget = new MonthlyBudget();
        when(budgetRepo.findByUserIdAndId(anyLong(), anyLong())).thenReturn(Optional.of(budget));
        try (MockedStatic<TransactionSynchronizationManager> mockTx = mockStatic(
                TransactionSynchronizationManager.class)) {
            mockTx.when(TransactionSynchronizationManager::isSynchronizationActive).thenReturn(true);
            mockTx.when(() -> TransactionSynchronizationManager.registerSynchronization(any()))
                    .thenAnswer(invocation -> {
                        Object sync = invocation.getArgument(0);
                        try {
                            sync.getClass().getMethod("afterCommit").invoke(sync);
                            sync.getClass().getMethod("afterCompletion", int.class).invoke(sync, 0);
                        } catch (Exception ignored) {
                        }
                        return null;
                    });
            monthlyBudgetService.deleteBudget(1L, 1L);
            verify(budgetRepo).delete(budget);
        }
    }

    @Test
    void testUpdateTriggeredState_AllBranches() throws Exception {
        MonthlyBudget budget = mock(MonthlyBudget.class);
        when(budget.getYearMonth()).thenReturn(java.time.YearMonth.of(2024, 5));
        Category cat = mock(Category.class);
        when(cat.getName()).thenReturn("TestCat");
        when(budget.getCategory()).thenReturn(cat);
        when(budget.getPlannedAmount()).thenReturn(new BigDecimal("100.00"));
        BudgetAlert alert = new BudgetAlert();
        alert.setThresholdPercent(50);
        // Case: triggeredAmount null, triggeredAt null, title/message change
        var m = MonthlyBudgetService.class.getDeclaredMethod("updateTriggeredState", MonthlyBudget.class,
                BudgetAlert.class, BigDecimal.class, BigDecimal.class);
        m.setAccessible(true);
        Object result = m.invoke(monthlyBudgetService, budget, alert, new BigDecimal("10.00"), new BigDecimal("0.5"));
        assertTrue((Boolean) result);
        // Case: triggeredAmount set, triggeredAt set, title/message same
        alert.setTriggeredAmount(new BigDecimal("10.00"));
        alert.setTriggeredAt(java.time.Instant.now());
        alert.setTitle("TestCat budget reached 50%");
        alert.setMessage("msg");
        result = m.invoke(monthlyBudgetService, budget, alert, new BigDecimal("10.00"), new BigDecimal("0.5"));
        assertTrue((Boolean) result);
    }

    @Test
    void testResetAlert_AllBranches() throws Exception {
        BudgetAlert alert = new BudgetAlert();
        alert.setTriggeredAt(java.time.Instant.now());
        alert.setTriggeredAmount(new BigDecimal("10.00"));
        alert.setTitle("title");
        alert.setMessage("msg");
        alert.setDismissed(true);
        var m = MonthlyBudgetService.class.getDeclaredMethod("resetAlert", BudgetAlert.class);
        m.setAccessible(true);
        boolean changed = (boolean) m.invoke(monthlyBudgetService, alert);
        assertTrue(changed);
        // Already reset
        changed = (boolean) m.invoke(monthlyBudgetService, alert);
        assertFalse(changed);
    }

    @Test
    void testCalculateSpentAmount_CategoryNullAndNotNull() throws Exception {
        MonthlyBudget budget = mock(MonthlyBudget.class);
        when(budget.getUser()).thenReturn(mock(au.edu.sydney.uni.trackerbackend.model.User.class));
        when(budget.getYearMonth()).thenReturn(java.time.YearMonth.of(2024, 5));
        when(budget.getCategory()).thenReturn(null);
        when(budget.getUser().getId()).thenReturn(1L);
        when(transactionRepo.sumByUserAndMonth(anyLong(), any())).thenReturn(new BigDecimal("10.00"));
        var m = MonthlyBudgetService.class.getDeclaredMethod("calculateSpentAmount", MonthlyBudget.class);
        m.setAccessible(true);
        assertEquals(new BigDecimal("10.00"), m.invoke(monthlyBudgetService, budget));
        // With category
        Category cat = mock(Category.class);
        when(budget.getCategory()).thenReturn(cat);
        when(cat.getId()).thenReturn(2L);
        when(transactionRepo.sumByUserAndCategoryAndMonth(anyLong(), anyLong(), any()))
                .thenReturn(new BigDecimal("5.00"));
        assertEquals(new BigDecimal("5.00"), m.invoke(monthlyBudgetService, budget));
    }

    @Test
    void testToResAndCategoryRes() throws Exception {
        // categoryRes
        Category c = mock(Category.class);
        when(c.getId()).thenReturn(1L);
        when(c.getName()).thenReturn("Test");
        when(c.getIcon()).thenReturn("icon");
        when(c.getUser()).thenReturn(null);
        when(c.isActive()).thenReturn(true);
        var m = MonthlyBudgetService.class.getDeclaredMethod("categoryRes", Category.class);
        m.setAccessible(true);
        Object res = m.invoke(monthlyBudgetService, c);
        assertNotNull(res);
        // toRes
        MonthlyBudget totalBudget = mock(MonthlyBudget.class);
        when(totalBudget.getId()).thenReturn(1L);
        when(totalBudget.getPlannedAmount()).thenReturn(new BigDecimal("100.00"));
        when(totalBudget.getAlerts()).thenReturn(List.of());
        MonthlyBudget catBudget = mock(MonthlyBudget.class);
        when(catBudget.getId()).thenReturn(2L);
        when(catBudget.getCategory()).thenReturn(c);
        when(catBudget.getPlannedAmount()).thenReturn(new BigDecimal("50.00"));
        when(catBudget.getAlerts()).thenReturn(List.of());
        var toResM = MonthlyBudgetService.class.getDeclaredMethod("toRes", java.time.YearMonth.class,
                MonthlyBudget.class, List.class);
        toResM.setAccessible(true);
        Object res2 = toResM.invoke(monthlyBudgetService, java.time.YearMonth.of(2024, 5), totalBudget,
                List.of(catBudget));
        assertNotNull(res2);
    }

    @Test
    void testSyncBudgetAlerts_NullList() throws Exception {
        MonthlyBudget budget = new MonthlyBudget();
        var m = MonthlyBudgetService.class.getDeclaredMethod("syncBudgetAlerts", MonthlyBudget.class, List.class);
        m.setAccessible(true);
        boolean changed = (boolean) m.invoke(monthlyBudgetService, budget, (Object) null);
        assertFalse(changed);
    }

    @Mock
    private MonthlyBudgetRepository budgetRepo;
    @Mock
    private CategoryRepository categoryRepo;
    @Mock
    private UserRepository userRepo;
    @Mock
    private CategoryService categoryService;
    @Mock
    private TransactionRepository transactionRepo;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private MonthlyBudgetService monthlyBudgetService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSyncBudgetAlerts_RemovesAndAddsAlerts() throws Exception {
        MonthlyBudget budget = new MonthlyBudget();
        BudgetAlert alert = new BudgetAlert();
        alert.setThresholdPercent(10);
        budget.getAlerts().add(alert);
        var m = MonthlyBudgetService.class.getDeclaredMethod("syncBudgetAlerts", MonthlyBudget.class, List.class);
        m.setAccessible(true);
        // Remove alert
        boolean changed = (boolean) m.invoke(monthlyBudgetService, budget, List.of(20));
        assertTrue(changed);
        // Add alert
        changed = (boolean) m.invoke(monthlyBudgetService, budget, List.of(20, 30));
        assertTrue(changed);
    }

    @Test
    void testRefreshBudgetAlerts_TriggersAndResets() throws Exception {
        MonthlyBudget budget = mock(MonthlyBudget.class);
        when(budget.getPlannedAmount()).thenReturn(new BigDecimal("100.00"));
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(budget.getUser()).thenReturn(user);
        when(budget.getYearMonth()).thenReturn(java.time.YearMonth.of(2024, 5));
        when(budget.getCategory()).thenReturn(null);
        BudgetAlert alert = new BudgetAlert();
        alert.setThresholdPercent(50);
        List<BudgetAlert> alerts = new java.util.ArrayList<>();
        alerts.add(alert);
        when(budget.getAlerts()).thenReturn(alerts);
        // Mock spent amount
        when(transactionRepo.sumByUserAndMonth(anyLong(), any())).thenReturn(new BigDecimal("60.00"));
        var m = MonthlyBudgetService.class.getDeclaredMethod("refreshBudgetAlerts", MonthlyBudget.class);
        m.setAccessible(true);
        boolean changed = (boolean) m.invoke(monthlyBudgetService, budget);
        assertTrue(changed);
        // Now test reset
        alert.setLatestRatio(new BigDecimal("0.6"));
        alert.setTriggeredAt(java.time.Instant.now());
        alert.setTriggeredAmount(new BigDecimal("60.00"));
        changed = (boolean) m.invoke(monthlyBudgetService, budget);
        assertFalse(changed);
    }

    @Test
    void testRefreshBudgetAlertsForBudget_NotFound() throws Exception {
        when(budgetRepo.findByUserIdAndYearMonthAndCategoryIsNull(anyLong(), any())).thenReturn(Optional.empty());
        var m = MonthlyBudgetService.class.getDeclaredMethod("refreshBudgetAlertsForBudget", Long.class,
                java.time.YearMonth.class, Long.class);
        m.setAccessible(true);
        boolean changed = (boolean) m.invoke(monthlyBudgetService, 1L, java.time.YearMonth.of(2024, 5), null);
        assertFalse(changed);
    }

    @Test
    void testRefreshBudgetAlertsForTransaction_CallsBothPaths() {
        MonthlyBudget budget = mock(MonthlyBudget.class);
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(budget.getUser()).thenReturn(user);
        when(budget.getYearMonth()).thenReturn(java.time.YearMonth.of(2024, 5));
        when(budget.getCategory()).thenReturn(null);
        when(budget.getPlannedAmount()).thenReturn(new BigDecimal("100.00"));
        List<BudgetAlert> alerts = new java.util.ArrayList<>();
        BudgetAlert alert = new BudgetAlert();
        alert.setThresholdPercent(50);
        alerts.add(alert);
        when(budget.getAlerts()).thenReturn(alerts);
        when(budgetRepo.findByUserIdAndYearMonthAndCategoryIsNull(anyLong(), any())).thenReturn(Optional.of(budget));
        when(budgetRepo.findByUserIdAndYearMonthAndCategoryId(anyLong(), any(), anyLong()))
                .thenReturn(Optional.of(budget));
        when(transactionRepo.sumByUserAndMonth(anyLong(), any())).thenReturn(BigDecimal.ZERO);
        boolean changed = monthlyBudgetService.refreshBudgetAlertsForTransaction(1L, java.time.LocalDate.of(2024, 5, 1),
                2L);
        assertTrue(changed);
    }

    @Test
    void testGetAllBudgets_Empty() {
        when(budgetRepo.findDistinctYearMonthByUserId(anyLong())).thenReturn(List.of());
        List<?> result = monthlyBudgetService.getAllBudgets(1L);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllBudgets_WithBudgets() {
        when(budgetRepo.findDistinctYearMonthByUserId(anyLong())).thenReturn(List.of(java.time.YearMonth.of(2024, 5)));
        MonthlyBudget totalBudget = new MonthlyBudget();
        when(budgetRepo.findByUserIdAndYearMonthAndCategoryIsNull(anyLong(), any()))
                .thenReturn(Optional.of(totalBudget));
        when(budgetRepo.findByUserIdAndYearMonthAndActiveCategory(anyLong(), any())).thenReturn(List.of());
        List<?> result = monthlyBudgetService.getAllBudgets(1L);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testServiceNotNull() {
        assertNotNull(monthlyBudgetService);
    }

    @Test
    void testGetBudgetAlertThresholds() {
        MonthlyBudget budget = mock(MonthlyBudget.class);
        BudgetAlert alert1 = mock(BudgetAlert.class);
        BudgetAlert alert2 = mock(BudgetAlert.class);
        when(alert1.getThresholdPercent()).thenReturn(10);
        when(alert2.getThresholdPercent()).thenReturn(20);
        when(budget.getAlerts()).thenReturn(List.of(alert1, alert2));
        List<Integer> result = monthlyBudgetService.getBudgetAlertThresholds(budget);
        assertEquals(List.of(10, 20), result);
    }

    @Test
    void testCalculateUtilisation() throws Exception {
        var m = MonthlyBudgetService.class.getDeclaredMethod("calculateUtilisation", BigDecimal.class,
                BigDecimal.class);
        m.setAccessible(true);
        assertEquals(BigDecimal.ZERO, m.invoke(monthlyBudgetService, null, null));
        assertEquals(BigDecimal.ONE, m.invoke(monthlyBudgetService, new BigDecimal("1"), BigDecimal.ZERO));
        assertEquals(new BigDecimal("0.5000"),
                m.invoke(monthlyBudgetService, new BigDecimal("5.0"), new BigDecimal("10.0")));
    }

    @Test
    void testFormatAmount() throws Exception {
        var m = MonthlyBudgetService.class.getDeclaredMethod("formatAmount", BigDecimal.class);
        m.setAccessible(true);
        assertEquals("0.00", m.invoke(monthlyBudgetService, (Object) null));
        assertEquals("1.23", m.invoke(monthlyBudgetService, new BigDecimal("1.23")));
    }

    @Test
    void testBuildAlertTitleAndMessage() throws Exception {
        MonthlyBudget budget = mock(MonthlyBudget.class);
        Category cat = mock(Category.class);
        when(budget.getCategory()).thenReturn(cat);
        when(cat.getName()).thenReturn("Food");
        when(budget.getYearMonth()).thenReturn(java.time.YearMonth.of(2024, 5));
        var titleM = MonthlyBudgetService.class.getDeclaredMethod("buildAlertTitle", MonthlyBudget.class, int.class);
        titleM.setAccessible(true);
        assertTrue(((String) titleM.invoke(monthlyBudgetService, budget, 50)).contains("Food budget"));
        when(budget.getCategory()).thenReturn(null);
        assertTrue(((String) titleM.invoke(monthlyBudgetService, budget, 50)).contains("Total budget"));

        var msgM = MonthlyBudgetService.class.getDeclaredMethod("buildAlertMessage", MonthlyBudget.class,
                BigDecimal.class, BigDecimal.class, int.class);
        msgM.setAccessible(true);
        when(budget.getPlannedAmount()).thenReturn(new BigDecimal("100.00"));
        assertTrue(
                ((String) msgM.invoke(monthlyBudgetService, budget, new BigDecimal("50.00"), new BigDecimal("0.5"), 50))
                        .contains("50%"));
    }

    @Test
    void testCheckExistingBudget() {
        MonthlyBudget budget = mock(MonthlyBudget.class);
        when(budgetRepo.findByUserIdAndYearMonthAndCategoryId(anyLong(), any(), anyLong()))
                .thenReturn(Optional.of(budget));
        assertEquals(budget, monthlyBudgetService.checkExistingBudget(1L, "2024-05", 2L));
        when(budgetRepo.findByUserIdAndYearMonthAndCategoryId(anyLong(), any(), anyLong()))
                .thenReturn(Optional.empty());
        assertNull(monthlyBudgetService.checkExistingBudget(1L, "2024-05", 2L));
    }

    @Test
    void testCreateMonthlyBudget() {
        MonthlyBudget budget = new MonthlyBudget();
        // Set id via reflection since BaseModel.id has no setter
        try {
            var idField = budget.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(budget, 1L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        budget.setYearMonth(java.time.YearMonth.of(2024, 5));
        budget.setPlannedAmount(new BigDecimal("100.00"));
        when(userRepo.getReferenceById(anyLong())).thenReturn(mock(au.edu.sydney.uni.trackerbackend.model.User.class));
        when(categoryRepo.getReferenceById(anyLong())).thenReturn(mock(Category.class));
        when(budgetRepo.save(any())).thenReturn(budget);
        try (MockedStatic<TransactionSynchronizationManager> mockTx = mockStatic(
                TransactionSynchronizationManager.class)) {
            var res = monthlyBudgetService.createMonthlyBudget(1L, 2L, new BigDecimal("100.00"),
                    java.time.YearMonth.of(2024, 5), List.of(10, 20));
            assertNotNull(res);
            mockTx.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testCreateMonthlyBudgetNegativeAmount() {
        assertThrows(ResponseStatusException.class, () -> monthlyBudgetService.createMonthlyBudget(1L, 2L,
                new BigDecimal("-1.00"), java.time.YearMonth.of(2024, 5), List.of(10)));
    }

    @Test
    void testUpdateMonthlyBudget() {
        MonthlyBudget budget = mock(MonthlyBudget.class);
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(budget.getUser()).thenReturn(user);
        when(budget.getYearMonth()).thenReturn(java.time.YearMonth.of(2024, 5));
        when(budget.getCategory()).thenReturn(null);
        when(budget.getPlannedAmount()).thenReturn(new BigDecimal("100.00"));
        List<BudgetAlert> alerts = new java.util.ArrayList<>();
        BudgetAlert alert = new BudgetAlert();
        alert.setThresholdPercent(50);
        alerts.add(alert);
        when(budget.getAlerts()).thenReturn(alerts);
        when(budgetRepo.findByUserIdAndId(anyLong(), anyLong())).thenReturn(Optional.of(budget));
        when(categoryRepo.getReferenceById(anyLong())).thenReturn(mock(Category.class));
        when(budgetRepo.save(any())).thenReturn(budget);
        try (MockedStatic<TransactionSynchronizationManager> mockTx = mockStatic(
                TransactionSynchronizationManager.class)) {
            var res = monthlyBudgetService.updateMonthlyBudget(1L, 1L, java.time.YearMonth.of(2024, 5), 2L,
                    new BigDecimal("100.00"), List.of(10));
            assertNotNull(res);
            mockTx.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testUpdateMonthlyBudgetNotFound() {
        when(budgetRepo.findByUserIdAndId(anyLong(), anyLong())).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> monthlyBudgetService.updateMonthlyBudget(1L, 1L,
                java.time.YearMonth.of(2024, 5), 2L, new BigDecimal("100.00"), List.of(10)));
    }

    @Test
    void testDeleteBudget() {
        MonthlyBudget budget = new MonthlyBudget();
        when(budgetRepo.findByUserIdAndId(anyLong(), anyLong())).thenReturn(Optional.of(budget));
        try (MockedStatic<TransactionSynchronizationManager> mockTx = mockStatic(
                TransactionSynchronizationManager.class)) {
            monthlyBudgetService.deleteBudget(1L, 1L);
            verify(budgetRepo).delete(budget);
            mockTx.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testDeleteBudgetNotFound() {
        when(budgetRepo.findByUserIdAndId(anyLong(), anyLong())).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> monthlyBudgetService.deleteBudget(1L, 1L));
    }
}
