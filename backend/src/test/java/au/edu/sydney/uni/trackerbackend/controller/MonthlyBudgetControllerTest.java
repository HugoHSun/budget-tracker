
package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.BudgetRecordRes;
import au.edu.sydney.uni.trackerbackend.dto.MonthlyBudgetRes;
import au.edu.sydney.uni.trackerbackend.model.MonthlyBudget;
import au.edu.sydney.uni.trackerbackend.service.MonthlyBudgetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MonthlyBudgetControllerTest {
    @Mock
    private MonthlyBudgetService monthlyBudgetService;

    @InjectMocks
    private MonthlyBudgetController monthlyBudgetController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllMonthlyBudgets() {
        when(monthlyBudgetService.getAllBudgets(1L)).thenReturn(Collections.emptyList());
        ResponseEntity<List<MonthlyBudgetRes>> response = monthlyBudgetController.getAllMonthlyBudgets(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(monthlyBudgetService).getAllBudgets(1L);
    }

    @Test
    void testCheckBudgetExistence_found() {
        MonthlyBudget mockBudget = mock(MonthlyBudget.class);
        when(monthlyBudgetService.checkExistingBudget(eq(1L), eq("2024-01"), eq(2L))).thenReturn(mockBudget);
        when(mockBudget.getId()).thenReturn(1L);
        when(mockBudget.getPlannedAmount()).thenReturn(BigDecimal.TEN);
        when(monthlyBudgetService.getBudgetAlertThresholds(mockBudget)).thenReturn(List.of(10, 20));

        ResponseEntity<MonthlyBudgetController.BudgetCheckResponse> response = monthlyBudgetController
                .checkBudgetExistence(1L, "2024-01", 2L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        MonthlyBudgetController.BudgetCheckResponse body = response.getBody();
        assertNotNull(body);
        assertTrue(body.exists());
        assertEquals(1L, body.existingBudgetId());
        assertEquals(BigDecimal.TEN, body.existingPlannedAmount());
        assertEquals(List.of(10, 20), body.existingAlerts());
    }

    @Test
    void testCheckBudgetExistence_notFound() {
        when(monthlyBudgetService.checkExistingBudget(eq(1L), eq("2024-01"), isNull())).thenReturn(null);
        ResponseEntity<MonthlyBudgetController.BudgetCheckResponse> response = monthlyBudgetController
                .checkBudgetExistence(1L, "2024-01", null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        MonthlyBudgetController.BudgetCheckResponse body = response.getBody();
        assertNotNull(body);
        assertFalse(body.exists());
        assertNull(body.existingBudgetId());
        assertNull(body.existingPlannedAmount());
        assertNull(body.existingAlerts());
    }

    @Test
    void testCreateBudget() {
        MonthlyBudgetController.CreateOrUpdateBudgetReq req = new MonthlyBudgetController.CreateOrUpdateBudgetReq(1L,
                BigDecimal.TEN, YearMonth.of(2024, 1), List.of(10, 20));
        BudgetRecordRes res = new BudgetRecordRes(1L, YearMonth.of(2024, 1), null, BigDecimal.TEN);
        when(monthlyBudgetService.createMonthlyBudget(eq(1L), eq(1L), eq(BigDecimal.TEN), eq(YearMonth.of(2024, 1)),
                eq(List.of(10, 20)))).thenReturn(res);
        ResponseEntity<BudgetRecordRes> response = monthlyBudgetController.create(1L, req);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("/api/budgets/1", response.getHeaders().getFirst(HttpHeaders.LOCATION));
        assertEquals(res, response.getBody());
    }

    @Test
    void testUpdateBudget() {
        MonthlyBudgetController.CreateOrUpdateBudgetReq req = new MonthlyBudgetController.CreateOrUpdateBudgetReq(2L,
                BigDecimal.valueOf(20), YearMonth.of(2024, 2), List.of(30, 40));
        BudgetRecordRes res = new BudgetRecordRes(2L, YearMonth.of(2024, 2), null, BigDecimal.valueOf(20));
        when(monthlyBudgetService.updateMonthlyBudget(eq(1L), eq(2L), eq(YearMonth.of(2024, 2)), eq(2L),
                eq(BigDecimal.valueOf(20)), eq(List.of(30, 40)))).thenReturn(res);
        ResponseEntity<BudgetRecordRes> response = monthlyBudgetController.update(1L, 2L, req);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("/api/budgets/2", response.getHeaders().getFirst(HttpHeaders.LOCATION));
        assertEquals(res, response.getBody());
    }

    @Test
    void testDeleteBudget() {
        doNothing().when(monthlyBudgetService).deleteBudget(1L, 3L);
        ResponseEntity<Void> response = monthlyBudgetController.delete(1L, 3L);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(monthlyBudgetService).deleteBudget(1L, 3L);
    }

    @Test
    void testCreateBudget_invalidAmount() {
        MonthlyBudgetController.CreateOrUpdateBudgetReq req = new MonthlyBudgetController.CreateOrUpdateBudgetReq(1L,
                BigDecimal.valueOf(-10), YearMonth.of(2024, 1), List.of(10, 20));
        when(monthlyBudgetService.createMonthlyBudget(eq(1L), eq(1L), eq(BigDecimal.valueOf(-10)),
                eq(YearMonth.of(2024, 1)), eq(List.of(10, 20))))
                .thenThrow(new RuntimeException("Planned amount must be zero or positive"));
        assertThrows(RuntimeException.class, () -> monthlyBudgetController.create(1L, req));
    }

    @Test
    void testUpdateBudget_notFound() {
        MonthlyBudgetController.CreateOrUpdateBudgetReq req = new MonthlyBudgetController.CreateOrUpdateBudgetReq(2L,
                BigDecimal.valueOf(20), YearMonth.of(2024, 2), List.of(30, 40));
        when(monthlyBudgetService.updateMonthlyBudget(eq(1L), eq(2L), eq(YearMonth.of(2024, 2)), eq(2L),
                eq(BigDecimal.valueOf(20)), eq(List.of(30, 40))))
                .thenThrow(new RuntimeException("Monthly budget not found"));
        assertThrows(RuntimeException.class, () -> monthlyBudgetController.update(1L, 2L, req));
    }
}
