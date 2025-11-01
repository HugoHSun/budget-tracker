package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.service.BudgetAlertService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BudgetAlertControllerTest {

    @Mock
    private BudgetAlertService budgetAlertService;

    @InjectMocks
    private BudgetAlertController budgetAlertController;

    @Test
    void testGetVisibleAlerts() {
        BudgetAlertController.BudgetAlertListRes res =
            new BudgetAlertController.BudgetAlertListRes(2, List.of());
        when(budgetAlertService.getVisibleAlertsWithCount(1L)).thenReturn(res);

        ResponseEntity<BudgetAlertController.BudgetAlertListRes> response =
            budgetAlertController.getVisibleAlerts(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(res, response.getBody());
        verify(budgetAlertService).getVisibleAlertsWithCount(1L);
    }
}
