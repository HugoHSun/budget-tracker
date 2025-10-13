package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.service.SavingsGoalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SavingsGoalController.class)
class SavingsGoalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SavingsGoalService savingsGoalService;

    @Test
    @WithMockUser
    void testGetAllSavingsGoals() throws Exception {
        // Given
        List<SavingsGoalRes> goals = Arrays.asList(
                new SavingsGoalRes(1L, "Emergency Fund", "Emergency savings",
                        new BigDecimal("1500.00"), new BigDecimal("5000.00"),
                        LocalDate.now().minusDays(30), LocalDate.of(2024, 12, 31)));
        when(savingsGoalService.getAllGoals(anyLong())).thenReturn(goals);

        // When & Then
        mockMvc.perform(get("/api/goals")
                .with(user("testuser")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Emergency Fund"));
    }

    @Test
    @WithMockUser
    void testCreateSavingsGoal() throws Exception {
        // Given
        SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                "Vacation Fund",
                "Summer vacation",
                new BigDecimal("3000.00"),
                LocalDate.of(2024, 6, 30));

        SavingsGoalRes response = new SavingsGoalRes(1L, "Vacation Fund", "Summer vacation",
                BigDecimal.ZERO, new BigDecimal("3000.00"), LocalDate.now(), LocalDate.of(2024, 6, 30));

        when(savingsGoalService.createSavingsGoal(anyLong(), eq("Vacation Fund"), eq("Summer vacation"),
                eq(new BigDecimal("3000.00")), eq(LocalDate.of(2024, 6, 30))))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/goals")
                .with(csrf())
                .with(user("testuser"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/goals/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Vacation Fund"));
    }

    @Test
    @WithMockUser
    void testUpdateSavingsGoal() throws Exception {
        // Given
        Long goalId = 1L;
        SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                "Updated Goal",
                "Updated description",
                new BigDecimal("4000.00"),
                LocalDate.of(2025, 12, 31));

        SavingsGoalRes response = new SavingsGoalRes(goalId, "Updated Goal", "Updated description",
                new BigDecimal("1000.00"), new BigDecimal("4000.00"), LocalDate.now(), LocalDate.of(2025, 12, 31));

        when(savingsGoalService.updateSavingsGoal(anyLong(), eq(goalId), eq("Updated Goal"),
                eq("Updated description"), eq(new BigDecimal("4000.00")), eq(LocalDate.of(2025, 12, 31))))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/goals/{id}", goalId)
                .with(csrf())
                .with(user("testuser"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(header().string("Location", "/api/goals/1"))
                .andExpect(jsonPath("$.name").value("Updated Goal"));
    }

    @Test
    @WithMockUser
    void testContributeToSavingsGoal() throws Exception {
        // Given
        Long goalId = 1L;
        SavingsGoalController.ContributeGoalReq request = new SavingsGoalController.ContributeGoalReq(
                new BigDecimal("500.00"));

        SavingsGoalRes response = new SavingsGoalRes(goalId, "Emergency Fund", "Emergency savings",
                new BigDecimal("2000.00"), new BigDecimal("5000.00"), LocalDate.now().minusDays(30),
                LocalDate.of(2024, 12, 31));

        when(savingsGoalService.contributeSavingsGoal(anyLong(), eq(goalId), eq(new BigDecimal("500.00"))))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/goals/{id}/contribute", goalId)
                .with(csrf())
                .with(user("testuser"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(header().string("Location", "/api/goals/1"))
                .andExpect(jsonPath("$.contributedAmount").value(2000.00));
    }

    @Test
    @WithMockUser
    void testDeleteSavingsGoal() throws Exception {
        // Given
        Long goalId = 1L;
        doNothing().when(savingsGoalService).deleteSavingsGoal(anyLong(), eq(goalId));

        // When & Then
        mockMvc.perform(delete("/api/goals/{id}", goalId)
                .with(csrf())
                .with(user("testuser")))
                .andExpect(status().isNoContent());

        verify(savingsGoalService).deleteSavingsGoal(anyLong(), eq(goalId));
    }

    @Test
    void testGetAllSavingsGoalsUnauthorized() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/goals"))
                .andExpect(status().isUnauthorized());
    }
}