package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.service.GoalAlertService;
import au.edu.sydney.uni.trackerbackend.service.SavingsGoalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SimpleSavingsGoalControllerUnitTest {

    @Mock
    private SavingsGoalService goalService;

    @InjectMocks
    private SavingsGoalController savingsGoalController;

    @BeforeEach
    void setUp() {
        // Setup is handled by @Mock and @InjectMocks annotations
    }

    @Test
    void testGetAllSavingsGoalsSuccess() {
        // Given
        long userId = 123L;
        List<SavingsGoalRes> mockGoals = Arrays.asList(
                new SavingsGoalRes(1L, "Vacation Fund", "Save for trip", new BigDecimal("500.00"),
                        new BigDecimal("2000.00"), LocalDate.now(), LocalDate.now().plusMonths(6)),
                new SavingsGoalRes(2L, "Emergency Fund", "Emergency savings", new BigDecimal("1000.00"),
                        new BigDecimal("5000.00"), LocalDate.now(), LocalDate.now().plusYears(1)));
        when(goalService.getAllGoals(userId)).thenReturn(mockGoals);

        // When
        ResponseEntity<List<SavingsGoalRes>> response = savingsGoalController.getAllSavingsGoals(userId);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockGoals, response.getBody());
        assertEquals(2, response.getBody().size());
        verify(goalService).getAllGoals(userId);
    }

    @Test
    void testGetAllSavingsGoalsEmptyList() {
        // Given
        long userId = 456L;
        List<SavingsGoalRes> emptyGoals = Collections.emptyList();
        when(goalService.getAllGoals(userId)).thenReturn(emptyGoals);

        // When
        ResponseEntity<List<SavingsGoalRes>> response = savingsGoalController.getAllSavingsGoals(userId);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(emptyGoals, response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(goalService).getAllGoals(userId);
    }

    @Test
    void testCreateSavingsGoalSuccess() {
        // Given
        long userId = 789L;
        SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                "New Goal", "Test description", new BigDecimal("1000.00"), LocalDate.of(2025, 12, 31));

        SavingsGoalRes mockGoal = new SavingsGoalRes(
                1L, "New Goal", "Test description", BigDecimal.ZERO, new BigDecimal("1000.00"), LocalDate.now(),
                LocalDate.of(2025, 12, 31));
        when(goalService.createSavingsGoal(userId, request.name(), request.description(), request.target(),
                request.endDate()))
                .thenReturn(mockGoal);

        // When
        ResponseEntity<SavingsGoalRes> response = savingsGoalController.create(userId, request);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(mockGoal, response.getBody());
        assertEquals("/api/goals/1", response.getHeaders().getFirst("Location"));
        verify(goalService).createSavingsGoal(userId, request.name(), request.description(), request.target(),
                request.endDate());
    }

    @Test
    void testUpdateSavingsGoalSuccess() {
        // Given
        long userId = 123L;
        Long goalId = 456L;
        SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                "Updated Goal", "Updated description", new BigDecimal("2000.00"), LocalDate.of(2025, 6, 30));

        SavingsGoalRes updatedGoal = new SavingsGoalRes(
                goalId, "Updated Goal", "Updated description", new BigDecimal("500.00"), new BigDecimal("2000.00"),
                LocalDate.now(), LocalDate.of(2025, 6, 30));
        when(goalService.updateSavingsGoal(userId, goalId, request.name(), request.description(), request.target(),
                request.endDate()))
                .thenReturn(updatedGoal);

        // When
        ResponseEntity<SavingsGoalRes> response = savingsGoalController.update(userId, goalId, request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(updatedGoal, response.getBody());
        assertEquals("/api/goals/456", response.getHeaders().getFirst("Location"));
        verify(goalService).updateSavingsGoal(userId, goalId, request.name(), request.description(), request.target(),
                request.endDate());
    }

    @Test
    void testContributeSavingsGoalSuccess() {
        // Given
        long userId = 789L;
        Long goalId = 123L;
        SavingsGoalController.ContributeGoalReq request = new SavingsGoalController.ContributeGoalReq(
                new BigDecimal("250.00"));

        SavingsGoalRes updatedGoal = new SavingsGoalRes(
                goalId, "Test Goal", "Test description", new BigDecimal("750.00"), new BigDecimal("1000.00"),
                LocalDate.now(), LocalDate.of(2025, 12, 31));
        when(goalService.contributeSavingsGoal(userId, goalId, request.amount()))
                .thenReturn(updatedGoal);

        // When
        ResponseEntity<SavingsGoalRes> response = savingsGoalController.contribute(userId, goalId, request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(updatedGoal, response.getBody());
        assertEquals("/api/goals/123", response.getHeaders().getFirst("Location"));
        verify(goalService).contributeSavingsGoal(userId, goalId, request.amount());
    }

    @Test
    void testDeleteSavingsGoalSuccess() {
        // Given
        Long userId = 456L;
        Long goalId = 789L;

        // When
        ResponseEntity<Void> response = savingsGoalController.delete(userId, goalId);

        // Then
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(goalService).deleteSavingsGoal(userId, goalId);
    }

    @Test
    void testCreateOrUpdateGoalReqRecord() {
        // Given
        String name = "Test Goal";
        String description = "Test description";
        BigDecimal target = new BigDecimal("5000.00");
        LocalDate endDate = LocalDate.of(2025, 12, 31);

        // When
        SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                name, description, target, endDate);

        // Then
        assertEquals(name, request.name());
        assertEquals(description, request.description());
        assertEquals(target, request.target());
        assertEquals(endDate, request.endDate());
    }

    @Test
    void testContributeGoalReqRecord() {
        // Given
        BigDecimal amount = new BigDecimal("100.00");

        // When
        SavingsGoalController.ContributeGoalReq request = new SavingsGoalController.ContributeGoalReq(amount);

        // Then
        assertEquals(amount, request.amount());
    }

    @Test
    void testSavingsGoalResRecord() {
        // Given
        Long id = 1L;
        String name = "Emergency Fund";
        String description = "For emergencies";
        BigDecimal contributedAmount = new BigDecimal("1500.00");
        BigDecimal targetAmount = new BigDecimal("5000.00");
        LocalDate createdAt = LocalDate.now();
        LocalDate endDate = LocalDate.of(2025, 12, 31);

        // When
        SavingsGoalRes goal = new SavingsGoalRes(id, name, description, contributedAmount, targetAmount, createdAt,
                endDate);

        // Then
        assertEquals(id, goal.id());
        assertEquals(name, goal.name());
        assertEquals(description, goal.description());
        assertEquals(contributedAmount, goal.contributedAmount());
        assertEquals(targetAmount, goal.targetAmount());
        assertEquals(createdAt, goal.createdAt());
        assertEquals(endDate, goal.endDate());
    }

    @Test
    void testCreateGoalWithVariousTargets() {
        // Given
        long userId = 555L;
        BigDecimal[] targets = {
                new BigDecimal("1.00"),
                new BigDecimal("999999.99"),
                new BigDecimal("1234.56")
        };

        for (BigDecimal target : targets) {
            SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                    "Test Goal", "Test description", target, LocalDate.of(2025, 12, 31));

            SavingsGoalRes mockGoal = new SavingsGoalRes(
                    1L, "Test Goal", "Test description", BigDecimal.ZERO, target, LocalDate.now(),
                    LocalDate.of(2025, 12, 31));
            when(goalService.createSavingsGoal(eq(userId), eq(request.name()), eq(request.description()), eq(target),
                    eq(request.endDate())))
                    .thenReturn(mockGoal);

            // When
            ResponseEntity<SavingsGoalRes> response = savingsGoalController.create(userId, request);

            // Then
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(target, response.getBody().targetAmount());
        }
    }

    @Test
    void testContributeVariousAmounts() {
        // Given
        long userId = 888L;
        Long goalId = 999L;
        BigDecimal[] amounts = { new BigDecimal("1.00"), new BigDecimal("500.50"), new BigDecimal("9999.99") };

        for (BigDecimal amount : amounts) {
            SavingsGoalController.ContributeGoalReq request = new SavingsGoalController.ContributeGoalReq(amount);

            SavingsGoalRes mockGoal = new SavingsGoalRes(
                    goalId, "Test Goal", "Test description", amount, new BigDecimal("10000.00"), LocalDate.now(),
                    LocalDate.of(2025, 12, 31));
            when(goalService.contributeSavingsGoal(userId, goalId, amount)).thenReturn(mockGoal);

            // When
            ResponseEntity<SavingsGoalRes> response = savingsGoalController.contribute(userId, goalId, request);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(amount, response.getBody().contributedAmount());
        }
    }

    @Test
    void testDeleteGoalWithDifferentIds() {
        // Given
        Long userId = 777L;
        Long[] goalIds = { 1L, 999L, 123456L };

        for (Long goalId : goalIds) {
            // When
            ResponseEntity<Void> response = savingsGoalController.delete(userId, goalId);

            // Then
            assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
            assertNull(response.getBody());
        }

        // Verify all delete calls were made
        for (Long goalId : goalIds) {
            verify(goalService).deleteSavingsGoal(userId, goalId);
        }
    }

    @Test
    void testGetAllGoalsWithDifferentUserIds() {
        // Test with multiple user IDs
        long[] userIds = { 1L, 100L, 999999L };

        for (long userId : userIds) {
            // Given
            List<SavingsGoalRes> mockGoals = Arrays.asList(
                    new SavingsGoalRes(1L, "Goal for " + userId, "Description", BigDecimal.ZERO,
                            new BigDecimal("1000.00"), LocalDate.now(), LocalDate.of(2025, 12, 31)));
            when(goalService.getAllGoals(userId)).thenReturn(mockGoals);

            // When
            ResponseEntity<List<SavingsGoalRes>> response = savingsGoalController.getAllSavingsGoals(userId);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().size());
            assertTrue(response.getBody().get(0).name().contains(String.valueOf(userId)));
        }

        verify(goalService, times(userIds.length)).getAllGoals(any(Long.class));
    }

    @Test
    void testSavingsGoalControllerConstructor() {
        // Given
        SavingsGoalService service = mock(SavingsGoalService.class);
        GoalAlertService alertService = mock(GoalAlertService.class);

        // When
        SavingsGoalController controller = new SavingsGoalController(service, alertService);

        // Then
        assertNotNull(controller);
    }

    @Test
    void testCreateOrUpdateGoalReqWithNullDescription() {
        // Given
        SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                "Test Goal", null, new BigDecimal("1000.00"), LocalDate.of(2025, 12, 31));

        // when or then
        assertEquals("Test Goal", request.name());
        assertNull(request.description());
        assertEquals(new BigDecimal("1000.00"), request.target());
        assertEquals(LocalDate.of(2025, 12, 31), request.endDate());
    }

    @Test
    void testCreateOrUpdateGoalReqWithEmptyDescription() {
        // Given
        SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                "Test Goal", "", new BigDecimal("1000.00"), LocalDate.of(2025, 12, 31));

        // When/Then
        assertEquals("Test Goal", request.name());
        assertEquals("", request.description());
        assertEquals(new BigDecimal("1000.00"), request.target());
        assertEquals(LocalDate.of(2025, 12, 31), request.endDate());
    }

    @Test
    void testCreateOrUpdateGoalReqWithLongDescription() {
        // Given
        String longDescription = "A".repeat(200);
        SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                "Test Goal", longDescription, new BigDecimal("1000.00"), LocalDate.of(2025, 12, 31));

        // When/Then
        assertEquals("Test Goal", request.name());
        assertEquals(longDescription, request.description());
        assertEquals(200, request.description().length());
    }

    @Test
    void testContributeGoalReqWithMinimalAmount() {
        // Given
        SavingsGoalController.ContributeGoalReq request = new SavingsGoalController.ContributeGoalReq(
                new BigDecimal("0.01"));

        // When/Then
        assertEquals(new BigDecimal("0.01"), request.amount());
    }

    @Test
    void testCreateGoalWithFutureEndDate() {
        // Given
        LocalDate futureDate = LocalDate.now().plusYears(5);
        SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                "Long Term Goal", "Five year plan", new BigDecimal("50000.00"), futureDate);

        // When/Then
        assertEquals("Long Term Goal", request.name());
        assertEquals("Five year plan", request.description());
        assertEquals(new BigDecimal("50000.00"), request.target());
        assertEquals(futureDate, request.endDate());
        assertTrue(request.endDate().isAfter(LocalDate.now()));
    }
}