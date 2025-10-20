package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.model.SavingsGoal;
import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.SavingsGoalRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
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

    @Mock
    private UserRepository userRepository;

    @Mock
    private SavingsGoalRepository savingsGoalRepository;

    @Mock
    private NotificationService notificationService;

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