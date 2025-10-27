package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.service.BudgetAlertService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BudgetAlertControllerTest {
    @Mock
    private BudgetAlertService budgetAlertService;

    @InjectMocks
    private BudgetAlertController budgetAlertController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(budgetAlertController).build();
    }

    @Test
    void testGetVisibleAlerts() throws Exception {
        BudgetAlertController.BudgetAlertListRes res = new BudgetAlertController.BudgetAlertListRes(0, List.of());
        when(budgetAlertService.getVisibleAlertsWithCount(anyLong())).thenReturn(res);
        mockMvc.perform(get("/api/budgets/alerts").requestAttr("id", 1L))
                .andExpect(status().isOk());
        verify(budgetAlertService).getVisibleAlertsWithCount(1L);
    }
}
