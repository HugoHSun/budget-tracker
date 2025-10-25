package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.model.SavingsGoal;
import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.SavingsGoalRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserGoalThresholdPolicyRepository;
import au.edu.sydney.uni.trackerbackend.repository.GoalAlertRepository;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SavingsGoalServiceTest {
    @Test
    void testUpdateSavingsGoal_NullGoal() {
        Long userId = 1L;
        Long goalId = 999L;
        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () ->
            savingsGoalService.updateSavingsGoal(userId, goalId, "n", "d", new BigDecimal("1000"), LocalDate.now().plusDays(1)));
    }

    @Test
    void testContributeSavingsGoal_GoalNotFound() {
        Long userId = 1L;
        Long goalId = 999L;
        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () ->
            savingsGoalService.contributeSavingsGoal(userId, goalId, new BigDecimal("10")));
    }

    @Test
    void testDeleteSavingsGoal_NullGoal() {
        Long userId = 1L;
        Long goalId = 999L;
        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () ->
            savingsGoalService.deleteSavingsGoal(userId, goalId));
    }

    @Test
    void testGetAllGoals_NullUser() {
        when(savingsGoalRepository.findByUserId(null)).thenReturn(List.of());
        List<SavingsGoalRes> result = savingsGoalService.getAllGoals(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testUpdateGoalAlertThresholds_ZeroUser() {
        List<Integer> result = savingsGoalService.updateGoalAlertThresholds(0L, List.of(10, 20));
        assertNotNull(result);
    }

    @Test
    void testUpdateGoalAlertThresholds_NullThresholds() {
        List<Integer> result = savingsGoalService.updateGoalAlertThresholds(1L, null);
        assertNotNull(result);
    }

    @Test
    void testGetGoalAlertThresholds_ZeroUser() {
        List<Integer> result = savingsGoalService.getGoalAlertThresholds(0L);
        assertEquals(List.of(25, 50, 75, 100), result);
    }
    @Test
    void testToRes_NullGoal() {
        assertThrows(NullPointerException.class, () -> savingsGoalService.toRes(null));
    }

    @Test
    void testToRes_NullFields() {
        SavingsGoal goal = mock(SavingsGoal.class);
        when(goal.getId()).thenReturn(null);
        when(goal.getName()).thenReturn(null);
        when(goal.getDescription()).thenReturn(null);
        when(goal.getContributedAmount()).thenReturn(null);
        when(goal.getTargetAmount()).thenReturn(null);
        when(goal.getCreatedAt()).thenReturn(java.time.Instant.now());
        when(goal.getEndDate()).thenReturn(null);
        SavingsGoalRes res = savingsGoalService.toRes(goal);
        assertNotNull(res);
    }

    @Test
    void testUpdateSavingsGoal_NullTargetAmount() {
        Long userId = 1L;
        Long goalId = 1L;
        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.of(testGoal));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.updateSavingsGoal(userId, goalId, "n", "d", null,
                        LocalDate.now().plusDays(1)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void testUpdateSavingsGoal_InvalidTargetAmount() {
        Long userId = 1L;
        Long goalId = 1L;
        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.of(testGoal));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.updateSavingsGoal(userId, goalId, "n", "d", new BigDecimal("0.5"),
                        LocalDate.now().plusDays(1)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void testUpdateSavingsGoal_InvalidEndDate() {
        Long userId = 1L;
        Long goalId = 1L;
        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.of(testGoal));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.updateSavingsGoal(userId, goalId, "n", "d", new BigDecimal("1000"),
                        LocalDate.now().minusDays(1)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void testUpdateSavingsGoal_NullNameAndDescription() {
        Long userId = 1L;
        Long goalId = 1L;
        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.of(testGoal));
        when(savingsGoalRepository.save(any())).thenReturn(testGoal);
        try (MockedStatic<TransactionSynchronizationManager> mockTxManager = mockStatic(
                TransactionSynchronizationManager.class)) {
            SavingsGoalRes res = savingsGoalService.updateSavingsGoal(userId, goalId, null, null,
                    new BigDecimal("1000"), LocalDate.now().plusDays(1));
            assertNotNull(res);
        }
    }

    @Test
    void testContributeSavingsGoal_NullAmount() {
        Long userId = 1L;
        Long goalId = 1L;
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.contributeSavingsGoal(userId, goalId, null));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void testContributeSavingsGoal_NullContributedAmount() {
        Long userId = 1L;
        Long goalId = 1L;
        SavingsGoal goal = new SavingsGoal();
        goal.setTargetAmount(new BigDecimal("1000"));
        goal.setContributedAmount(null);
        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.of(goal));
        when(savingsGoalRepository.save(any())).thenReturn(goal);
        try (MockedStatic<TransactionSynchronizationManager> mockTxManager = mockStatic(
                TransactionSynchronizationManager.class)) {
            SavingsGoalRes res = savingsGoalService.contributeSavingsGoal(userId, goalId, new BigDecimal("10"));
            assertNotNull(res);
        }
    }

    @Test
    void testUpdateGoalAlertThresholds_EmptyList() {
        var policy = new au.edu.sydney.uni.trackerbackend.model.UserGoalThresholdPolicy();
        policy.setPolicyVersion(1);
        when(userGoalThresholdPolicyRepository.findByUserId(anyLong())).thenReturn(Optional.of(policy));
        when(userRepository.getReferenceById(anyLong())).thenReturn(testUser);
        when(userGoalThresholdPolicyRepository.save(any())).thenReturn(policy);
        when(savingsGoalRepository.findByUserId(anyLong())).thenReturn(List.of());
        when(goalAlertRepository.deleteByUserId(anyLong())).thenReturn(0);
        List<Integer> result = savingsGoalService.updateGoalAlertThresholds(1L, List.of());
        assertEquals(List.of(), result);
    }

    @Test
    void testNormaliseRatio() {
        assertEquals(new BigDecimal("0.0000"), invokeNormaliseRatio(null));
        assertEquals(new BigDecimal("0.0000"), invokeNormaliseRatio(new BigDecimal("-1")));
        assertEquals(new BigDecimal("1.0000"), invokeNormaliseRatio(new BigDecimal("1")));
        assertEquals(new BigDecimal("0.1234"), invokeNormaliseRatio(new BigDecimal("0.1234")));
    }

    private BigDecimal invokeNormaliseRatio(BigDecimal input) {
        try {
            var m = SavingsGoalService.class.getDeclaredMethod("normaliseRatio", BigDecimal.class);
            m.setAccessible(true);
            return (BigDecimal) m.invoke(savingsGoalService, input);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testThresholdToRatio() throws Exception {
        var m = SavingsGoalService.class.getDeclaredMethod("thresholdToRatio", int.class);
        m.setAccessible(true);
        assertEquals(new BigDecimal("0.25"), m.invoke(savingsGoalService, 25));
        assertEquals(new BigDecimal("1.00"), m.invoke(savingsGoalService, 100));
        assertEquals(new BigDecimal("0.00"), m.invoke(savingsGoalService, 0));
    }

    @Test
    void testBuildGoalAlertTitle() throws Exception {
        var m = SavingsGoalService.class.getDeclaredMethod("buildGoalAlertTitle", SavingsGoal.class, int.class);
        m.setAccessible(true);
        assertEquals("🏆 Goal Achieved!", m.invoke(savingsGoalService, testGoal, 100));
        assertEquals("🎯 Goal Milestone Reached!", m.invoke(savingsGoalService, testGoal, 50));
    }

    @Test
    void testBuildGoalAlertMessage() throws Exception {
        var m = SavingsGoalService.class.getDeclaredMethod("buildGoalAlertMessage", SavingsGoal.class, int.class);
        m.setAccessible(true);
        assertTrue(((String) m.invoke(savingsGoalService, testGoal, 100)).contains("fully achieved"));
        assertTrue(((String) m.invoke(savingsGoalService, testGoal, 50)).contains("reached 50%"));
    }

    @Test
    void testGetGoalAlertThresholds_DefaultAndCustom() {
        // Default
        when(userGoalThresholdPolicyRepository.findByUserId(anyLong())).thenReturn(Optional.empty());
        List<Integer> def = savingsGoalService.getGoalAlertThresholds(1L);
        assertEquals(List.of(25, 50, 75, 100), def);
        // Custom
        var policy = mock(au.edu.sydney.uni.trackerbackend.model.UserGoalThresholdPolicy.class);
        when(policy.getThresholds()).thenReturn(List.of(10, 20, 30));
        when(userGoalThresholdPolicyRepository.findByUserId(anyLong())).thenReturn(Optional.of(policy));
        List<Integer> custom = savingsGoalService.getGoalAlertThresholds(1L);
        assertEquals(List.of(10, 20, 30), custom);
    }

    @Test
    void testSyncGoalAlerts_NullPolicy() throws Exception {
        SavingsGoal goal = new SavingsGoal();
        when(userGoalThresholdPolicyRepository.findByUserId(anyLong())).thenReturn(Optional.empty());
        when(goalAlertRepository.findByGoalId(anyLong())).thenReturn(List.of());
        var m = SavingsGoalService.class.getDeclaredMethod("syncGoalAlerts", Long.class, SavingsGoal.class,
                BigDecimal.class, BigDecimal.class);
        m.setAccessible(true);
        m.invoke(savingsGoalService, 1L, goal, new BigDecimal("0.0"), new BigDecimal("1.0"));
    }

    @Test
    void testSyncGoalAlerts_ExistingAlerts() throws Exception {
        SavingsGoal goal = new SavingsGoal();
        var policy = mock(au.edu.sydney.uni.trackerbackend.model.UserGoalThresholdPolicy.class);
        when(policy.getThresholds()).thenReturn(List.of(25, 50, 100));
        when(policy.getPolicyVersion()).thenReturn(1);
        when(userGoalThresholdPolicyRepository.findByUserId(anyLong())).thenReturn(Optional.of(policy));
        var alert = mock(au.edu.sydney.uni.trackerbackend.model.GoalAlert.class);
        when(goalAlertRepository.findByGoalId(anyLong())).thenReturn(List.of(alert));
        when(goalAlertRepository.save(any())).thenReturn(alert);
        var m = SavingsGoalService.class.getDeclaredMethod("syncGoalAlerts", Long.class, SavingsGoal.class,
                BigDecimal.class, BigDecimal.class);
        m.setAccessible(true);
        m.invoke(savingsGoalService, 1L, goal, new BigDecimal("0.0"), new BigDecimal("1.0"));
    }

    @Test
    void testUpdateGoalAlertThresholds_InvalidPolicyVersion() {
        var policy = new au.edu.sydney.uni.trackerbackend.model.UserGoalThresholdPolicy();
        policy.setPolicyVersion(2);
        when(userGoalThresholdPolicyRepository.findByUserId(anyLong())).thenReturn(Optional.of(policy));
        when(userRepository.getReferenceById(anyLong())).thenReturn(testUser);
        when(userGoalThresholdPolicyRepository.save(any())).thenReturn(policy);
        when(savingsGoalRepository.findByUserId(anyLong())).thenReturn(List.of());
        when(goalAlertRepository.deleteByUserId(anyLong())).thenReturn(0);
        List<Integer> result = savingsGoalService.updateGoalAlertThresholds(1L, List.of());
        assertEquals(List.of(), result);
    }

    @Test
    void testToRes_NullCreatedAt() {
        SavingsGoal mockGoal = mock(SavingsGoal.class);
        when(mockGoal.getId()).thenReturn(1L);
        when(mockGoal.getName()).thenReturn("Emergency Fund");
        when(mockGoal.getDescription()).thenReturn("Emergency savings");
        when(mockGoal.getTargetAmount()).thenReturn(new BigDecimal("5000.00"));
        when(mockGoal.getContributedAmount()).thenReturn(new BigDecimal("1500.00"));
        when(mockGoal.getEndDate()).thenReturn(LocalDate.of(2024, 12, 31));
        when(mockGoal.getCreatedAt()).thenReturn(null);
        SavingsGoalRes result = savingsGoalService.toRes(mockGoal);
        assertNotNull(result);
    }

    @Test
    void testUpdateGoalAlertThresholds_AllBranches() {
        // Null/empty input
        var policy = new au.edu.sydney.uni.trackerbackend.model.UserGoalThresholdPolicy();
        policy.setPolicyVersion(1);
        when(userGoalThresholdPolicyRepository.findByUserId(anyLong())).thenReturn(Optional.of(policy));
        when(userRepository.getReferenceById(anyLong())).thenReturn(testUser);
        when(userGoalThresholdPolicyRepository.save(any())).thenReturn(policy);
        when(savingsGoalRepository.findByUserId(anyLong())).thenReturn(List.of());
        when(goalAlertRepository.deleteByUserId(anyLong())).thenReturn(0);
        List<Integer> result = savingsGoalService.updateGoalAlertThresholds(1L, null);
        assertEquals(List.of(), result);

        // Invalid value
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.updateGoalAlertThresholds(1L, List.of(0, 101, null)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());

        // Normal update
        when(userGoalThresholdPolicyRepository.findByUserId(anyLong())).thenReturn(Optional.empty());
        when(userGoalThresholdPolicyRepository.save(any())).thenReturn(policy);
        result = savingsGoalService.updateGoalAlertThresholds(1L, List.of(10, 20, 30));
        assertEquals(List.of(10, 20, 30), result);
    }

    @Test
    void testSyncGoalAlerts_UserAndPolicy() throws Exception {
        // Setup mocks for policyRepo and alertRepo
        var policy = mock(au.edu.sydney.uni.trackerbackend.model.UserGoalThresholdPolicy.class);
        when(policy.getThresholds()).thenReturn(List.of(25, 50, 100));
        when(policy.getPolicyVersion()).thenReturn(1);
        when(userGoalThresholdPolicyRepository.findByUserId(anyLong())).thenReturn(Optional.of(policy));
        when(goalAlertRepository.findByGoalId(anyLong())).thenReturn(List.of());
        when(goalAlertRepository.save(any())).thenReturn(null);
        // Call private syncGoalAlerts(Long,...)
        var m = SavingsGoalService.class.getDeclaredMethod("syncGoalAlerts", Long.class,
                au.edu.sydney.uni.trackerbackend.model.SavingsGoal.class, BigDecimal.class, BigDecimal.class);
        m.setAccessible(true);
        m.invoke(savingsGoalService, 1L, testGoal, new BigDecimal("0.0"), new BigDecimal("1.0"));
        // Call private syncGoalAlerts(UserGoalThresholdPolicy,...)
        var m2 = SavingsGoalService.class.getDeclaredMethod("syncGoalAlerts",
                au.edu.sydney.uni.trackerbackend.model.UserGoalThresholdPolicy.class,
                au.edu.sydney.uni.trackerbackend.model.SavingsGoal.class, BigDecimal.class, BigDecimal.class);
        m2.setAccessible(true);
        m2.invoke(savingsGoalService, policy, testGoal, new BigDecimal("0.0"), new BigDecimal("1.0"));
    }

    @Mock
    private UserRepository userRepository;

    @Mock
    private SavingsGoalRepository savingsGoalRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private UserGoalThresholdPolicyRepository userGoalThresholdPolicyRepository;

    @Mock
    private GoalAlertRepository goalAlertRepository;

    @InjectMocks
    private SavingsGoalService savingsGoalService;

    private User testUser;
    private SavingsGoal testGoal;

    @BeforeEach
    void setUp() {
        testUser = new User("test@example.com", "John", "Doe", "USD", "hashedPassword");
        testGoal = new SavingsGoal();
        testGoal.setUser(testUser);
        testGoal.setName("Emergency Fund");
        testGoal.setDescription("Emergency savings");
        testGoal.setTargetAmount(new BigDecimal("5000.00"));
        testGoal.setContributedAmount(new BigDecimal("1500.00"));
        testGoal.setEndDate(LocalDate.of(2024, 12, 31));
        // The createdAt field will be null in tests, but toRes handles this
    }

    @Test
    void testToRes() {
        // Given - Mock a goal with non-null createdAt
        SavingsGoal mockGoal = mock(SavingsGoal.class);
        when(mockGoal.getId()).thenReturn(1L);
        when(mockGoal.getName()).thenReturn("Emergency Fund");
        when(mockGoal.getDescription()).thenReturn("Emergency savings");
        when(mockGoal.getTargetAmount()).thenReturn(new BigDecimal("5000.00"));
        when(mockGoal.getContributedAmount()).thenReturn(new BigDecimal("1500.00"));
        when(mockGoal.getEndDate()).thenReturn(LocalDate.of(2024, 12, 31));
        when(mockGoal.getCreatedAt()).thenReturn(java.time.Instant.now());

        // When
        SavingsGoalRes result = savingsGoalService.toRes(mockGoal);

        // Then
        assertNotNull(result);
        assertEquals(mockGoal.getName(), result.name());
        assertEquals(mockGoal.getDescription(), result.description());
        assertEquals(mockGoal.getTargetAmount(), result.targetAmount());
        assertEquals(mockGoal.getContributedAmount(), result.contributedAmount());
        assertEquals(mockGoal.getEndDate(), result.endDate());
        assertNotNull(result.createdAt());
    }

    @Test
    void testGetAllGoals() {
        // Given
        Long userId = 1L;
        SavingsGoal mockGoal = mock(SavingsGoal.class);
        when(mockGoal.getId()).thenReturn(1L);
        when(mockGoal.getName()).thenReturn("Emergency Fund");
        when(mockGoal.getDescription()).thenReturn("Emergency savings");
        when(mockGoal.getTargetAmount()).thenReturn(new BigDecimal("5000.00"));
        when(mockGoal.getContributedAmount()).thenReturn(new BigDecimal("1500.00"));
        when(mockGoal.getEndDate()).thenReturn(LocalDate.of(2024, 12, 31));
        when(mockGoal.getCreatedAt()).thenReturn(java.time.Instant.now());

        List<SavingsGoal> goals = Arrays.asList(mockGoal);

        when(savingsGoalRepository.findByUserId(userId)).thenReturn(goals);

        // When
        List<SavingsGoalRes> result = savingsGoalService.getAllGoals(userId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(mockGoal.getName(), result.get(0).name());
    }

    @Test
    void testCreateSavingsGoalSuccess() {
        // Given
        Long userId = 1L;
        String name = "Vacation Fund";
        String description = "Summer vacation";
        BigDecimal targetAmount = new BigDecimal("3000.00");
        LocalDate endDate = LocalDate.of(2024, 6, 30);

        when(userRepository.getReferenceById(userId)).thenReturn(testUser);
        when(savingsGoalRepository.save(any(SavingsGoal.class))).thenReturn(testGoal);

        try (MockedStatic<TransactionSynchronizationManager> mockTxManager = mockStatic(
                TransactionSynchronizationManager.class)) {
            // When
            SavingsGoalRes result = savingsGoalService.createSavingsGoal(userId, name, description, targetAmount,
                    endDate);

            // Then
            assertNotNull(result);
            verify(savingsGoalRepository).save(any(SavingsGoal.class));
            mockTxManager.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testCreateSavingsGoalWithInvalidTargetAmount() {
        // Given
        Long userId = 1L;
        String name = "Invalid Goal";
        String description = "Test";
        BigDecimal targetAmount = BigDecimal.ZERO;
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        // when and then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.createSavingsGoal(userId, name, description, targetAmount, endDate));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Target amount must be at least $1", exception.getReason());
    }

    @Test
    void testCreateSavingsGoalWithPastEndDate() {
        // Given
        Long userId = 1L;
        String name = "Past Goal";
        String description = "Test";
        BigDecimal targetAmount = new BigDecimal("1000.00");
        LocalDate endDate = LocalDate.now().minusDays(1);

        // when and then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.createSavingsGoal(userId, name, description, targetAmount, endDate));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("End date for savings goal must be in the future", exception.getReason());
    }

    @Test
    void testCreateSavingsGoalWithNullEndDate() {
        // Given
        Long userId = 1L;
        String name = "Open Goal";
        String description = "No end date";
        BigDecimal targetAmount = new BigDecimal("2000.00");

        when(userRepository.getReferenceById(userId)).thenReturn(testUser);
        when(savingsGoalRepository.save(any(SavingsGoal.class))).thenReturn(testGoal);

        try (MockedStatic<TransactionSynchronizationManager> mockTxManager = mockStatic(
                TransactionSynchronizationManager.class)) {
            // When
            SavingsGoalRes result = savingsGoalService.createSavingsGoal(userId, name, description, targetAmount, null);

            // Then
            assertNotNull(result);
            verify(savingsGoalRepository).save(any(SavingsGoal.class));
            mockTxManager.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testUpdateSavingsGoalSuccess() {
        // Given
        Long userId = 1L;
        Long goalId = 1L;
        String name = "Updated Goal";
        String description = "Updated description";
        BigDecimal targetAmount = new BigDecimal("6000.00");
        LocalDate endDate = LocalDate.of(2025, 12, 31);

        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.of(testGoal));
        when(savingsGoalRepository.save(testGoal)).thenReturn(testGoal);

        try (MockedStatic<TransactionSynchronizationManager> mockTxManager = mockStatic(
                TransactionSynchronizationManager.class)) {
            // When
            SavingsGoalRes result = savingsGoalService.updateSavingsGoal(userId, goalId, name, description,
                    targetAmount, endDate);

            // Then
            assertNotNull(result);
            assertEquals(name.trim(), testGoal.getName());
            assertEquals(description.trim(), testGoal.getDescription());
            assertEquals(targetAmount, testGoal.getTargetAmount());
            assertEquals(endDate, testGoal.getEndDate());
            verify(savingsGoalRepository).save(testGoal);
            mockTxManager.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testUpdateSavingsGoalNotFound() {
        // Given
        Long userId = 1L;
        Long goalId = 999L;
        String name = "Not Found";
        String description = "Test";
        BigDecimal targetAmount = new BigDecimal("1000.00");
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.empty());

        // when and then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.updateSavingsGoal(userId, goalId, name, description, targetAmount, endDate));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Savings goal not found", exception.getReason());
    }

    @Test
    void testDeleteSavingsGoalSuccess() {
        // Given
        Long userId = 1L;
        Long goalId = 1L;

        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.of(testGoal));

        try (MockedStatic<TransactionSynchronizationManager> mockTxManager = mockStatic(
                TransactionSynchronizationManager.class)) {
            // When
            savingsGoalService.deleteSavingsGoal(userId, goalId);

            // Then
            verify(savingsGoalRepository).delete(testGoal);
            mockTxManager.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testDeleteSavingsGoalNotFound() {
        // Given
        Long userId = 1L;
        Long goalId = 999L;

        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.empty());

        // when and then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.deleteSavingsGoal(userId, goalId));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Savings goal not found", exception.getReason());
    }

    @Test
    void testContributeSavingsGoalSuccess() {
        // Given
        Long userId = 1L;
        Long goalId = 1L;
        BigDecimal amountToContribute = new BigDecimal("500.00");
        BigDecimal originalContribution = testGoal.getContributedAmount();

        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.of(testGoal));
        when(savingsGoalRepository.save(testGoal)).thenReturn(testGoal);

        try (MockedStatic<TransactionSynchronizationManager> mockTxManager = mockStatic(
                TransactionSynchronizationManager.class)) {
            // When
            SavingsGoalRes result = savingsGoalService.contributeSavingsGoal(userId, goalId, amountToContribute);

            // Then
            assertNotNull(result);
            assertEquals(originalContribution.add(amountToContribute), testGoal.getContributedAmount());
            verify(savingsGoalRepository).save(testGoal);
            mockTxManager.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testContributeSavingsGoalInvalidAmount() {
        // Given
        Long userId = 1L;
        Long goalId = 1L;
        BigDecimal amountToContribute = BigDecimal.ZERO;

        // when and then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.contributeSavingsGoal(userId, goalId, amountToContribute));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Amount to contribute must be at least $1", exception.getReason());
    }

    @Test
    void testContributeSavingsGoalNotFound() {
        // Given
        Long userId = 1L;
        Long goalId = 999L;
        BigDecimal amountToContribute = new BigDecimal("100.00");

        when(savingsGoalRepository.findByUserIdAndId(userId, goalId)).thenReturn(Optional.empty());

        // when and then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> savingsGoalService.contributeSavingsGoal(userId, goalId, amountToContribute));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Savings goal not found", exception.getReason());
    }
}