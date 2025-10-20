package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.SavingsGoalRes;
import au.edu.sydney.uni.trackerbackend.service.SavingsGoalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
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

        @MockitoBean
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

                // when and then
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

                // when and then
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
                                new BigDecimal("1000.00"), new BigDecimal("4000.00"), LocalDate.now(),
                                LocalDate.of(2025, 12, 31));

                when(savingsGoalService.updateSavingsGoal(anyLong(), eq(goalId), eq("Updated Goal"),
                                eq("Updated description"), eq(new BigDecimal("4000.00")),
                                eq(LocalDate.of(2025, 12, 31))))
                                .thenReturn(response);

                // when and then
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

                // when and then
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

                // when and then
                mockMvc.perform(delete("/api/goals/{id}", goalId)
                                .with(csrf())
                                .with(user("testuser")))
                                .andExpect(status().isNoContent());

                verify(savingsGoalService).deleteSavingsGoal(anyLong(), eq(goalId));
        }

        @Test
        void testGetAllSavingsGoalsUnauthorized() throws Exception {
                // when and then
                mockMvc.perform(get("/api/goals"))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        @WithMockUser
        void testCreateSavingsGoalValidationError() throws Exception {
                // Given - invalid request with blank name
                SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                                "", "Description",
                                BigDecimal.ZERO, LocalDate.now().plusDays(30));

                // when and then
                mockMvc.perform(post("/api/goals")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(savingsGoalService, never()).createSavingsGoal(anyLong(), anyString(), anyString(),
                                any(BigDecimal.class), any(LocalDate.class));
        }

        @Test
        @WithMockUser
        void testCreateSavingsGoalWithPastEndDate() throws Exception {
                // Given - end date in the past
                SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                                "Past Goal", "Description",
                                new BigDecimal("1000.00"), LocalDate.now().minusDays(1));

                // when and then
                mockMvc.perform(post("/api/goals")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(savingsGoalService, never()).createSavingsGoal(anyLong(), anyString(), anyString(),
                                any(BigDecimal.class), any(LocalDate.class));
        }

        @Test
        @WithMockUser
        void testCreateSavingsGoalWithZeroTarget() throws Exception {
                // Given - zero target amount
                SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                                "Zero Goal", "Description",
                                BigDecimal.ZERO, LocalDate.now().plusDays(30));

                // when and then
                mockMvc.perform(post("/api/goals")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(savingsGoalService, never()).createSavingsGoal(anyLong(), anyString(), anyString(),
                                any(BigDecimal.class), any(LocalDate.class));
        }

        @Test
        @WithMockUser
        void testCreateSavingsGoalWithLongDescription() throws Exception {
                // Given - description exceeding 200 characters
                String longDescription = "A".repeat(201);
                SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                                "Long Desc Goal", longDescription,
                                new BigDecimal("1000.00"), LocalDate.now().plusDays(30));

                // when and then
                mockMvc.perform(post("/api/goals")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(savingsGoalService, never()).createSavingsGoal(anyLong(), anyString(), anyString(),
                                any(BigDecimal.class), any(LocalDate.class));
        }

        @Test
        @WithMockUser
        void testContributeSavingsGoalValidationError() throws Exception {
                // Given - zero contribution amount
                Long goalId = 1L;
                SavingsGoalController.ContributeGoalReq request = new SavingsGoalController.ContributeGoalReq(
                                BigDecimal.ZERO);

                // when and then
                mockMvc.perform(post("/api/goals/{id}/contribute", goalId)
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(savingsGoalService, never()).contributeSavingsGoal(anyLong(), anyLong(), any(BigDecimal.class));
        }

        @Test
        @WithMockUser
        void testContributeSavingsGoalWithNegativeAmount() throws Exception {
                // Given - negative contribution amount
                Long goalId = 1L;
                SavingsGoalController.ContributeGoalReq request = new SavingsGoalController.ContributeGoalReq(
                                new BigDecimal("-10.00"));

                // when and then
                mockMvc.perform(post("/api/goals/{id}/contribute", goalId)
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(savingsGoalService, never()).contributeSavingsGoal(anyLong(), anyLong(), any(BigDecimal.class));
        }

        @Test
        @WithMockUser
        void testGetAllSavingsGoalsEmptyList() throws Exception {
                // Given
                when(savingsGoalService.getAllGoals(anyLong())).thenReturn(List.of());

                // when and then
                mockMvc.perform(get("/api/goals")
                                .with(user("testuser")))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$").isEmpty());

                verify(savingsGoalService).getAllGoals(anyLong());
        }

        @Test
        @WithMockUser
        void testCreateSavingsGoalServiceException() throws Exception {
                // Given
                SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                                "Test Goal", "Description",
                                new BigDecimal("1000.00"), LocalDate.now().plusDays(30));

                when(savingsGoalService.createSavingsGoal(anyLong(), eq("Test Goal"), eq("Description"),
                                any(BigDecimal.class), any(LocalDate.class)))
                                .thenThrow(new RuntimeException("Service error"));

                // when and then
                mockMvc.perform(post("/api/goals")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isInternalServerError());

                verify(savingsGoalService).createSavingsGoal(anyLong(), eq("Test Goal"), eq("Description"),
                                any(BigDecimal.class), any(LocalDate.class));
        }

        @Test
        @WithMockUser
        void testUpdateSavingsGoalServiceException() throws Exception {
                // Given
                Long goalId = 1L;
                SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                                "Updated Goal", "Updated Description",
                                new BigDecimal("2000.00"), LocalDate.now().plusDays(60));

                when(savingsGoalService.updateSavingsGoal(anyLong(), eq(goalId), eq("Updated Goal"),
                                eq("Updated Description"), any(BigDecimal.class), any(LocalDate.class)))
                                .thenThrow(new RuntimeException("Service error"));

                // when and then
                mockMvc.perform(put("/api/goals/{id}", goalId)
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isInternalServerError());

                verify(savingsGoalService).updateSavingsGoal(anyLong(), eq(goalId), eq("Updated Goal"),
                                eq("Updated Description"), any(BigDecimal.class), any(LocalDate.class));
        }

        @Test
        @WithMockUser
        void testContributeSavingsGoalServiceException() throws Exception {
                // Given
                Long goalId = 1L;
                SavingsGoalController.ContributeGoalReq request = new SavingsGoalController.ContributeGoalReq(
                                new BigDecimal("100.00"));

                when(savingsGoalService.contributeSavingsGoal(anyLong(), eq(goalId), any(BigDecimal.class)))
                                .thenThrow(new RuntimeException("Service error"));

                // when and then
                mockMvc.perform(post("/api/goals/{id}/contribute", goalId)
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isInternalServerError());

                verify(savingsGoalService).contributeSavingsGoal(anyLong(), eq(goalId), any(BigDecimal.class));
        }

        @Test
        @WithMockUser
        void testDeleteSavingsGoalServiceException() throws Exception {
                // Given
                Long goalId = 1L;
                doThrow(new RuntimeException("Service error"))
                                .when(savingsGoalService).deleteSavingsGoal(anyLong(), eq(goalId));

                // when and then
                mockMvc.perform(delete("/api/goals/{id}", goalId)
                                .with(csrf())
                                .with(user("testuser")))
                                .andExpect(status().isInternalServerError());

                verify(savingsGoalService).deleteSavingsGoal(anyLong(), eq(goalId));
        }

        @Test
        void testCreateSavingsGoalUnauthorized() throws Exception {
                // Given
                SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                                "Test Goal", "Description",
                                new BigDecimal("1000.00"), LocalDate.now().plusDays(30));

                // when and then
                mockMvc.perform(post("/api/goals")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isUnauthorized());

                verify(savingsGoalService, never()).createSavingsGoal(anyLong(), anyString(), anyString(),
                                any(BigDecimal.class), any(LocalDate.class));
        }

        @Test
        void testUpdateSavingsGoalUnauthorized() throws Exception {
                // Given
                Long goalId = 1L;
                SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                                "Updated Goal", "Updated Description",
                                new BigDecimal("2000.00"), LocalDate.now().plusDays(60));

                // when and then
                mockMvc.perform(put("/api/goals/{id}", goalId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isUnauthorized());

                verify(savingsGoalService, never()).updateSavingsGoal(anyLong(), anyLong(), anyString(), anyString(),
                                any(BigDecimal.class), any(LocalDate.class));
        }

        @Test
        void testContributeSavingsGoalUnauthorized() throws Exception {
                // Given
                Long goalId = 1L;
                SavingsGoalController.ContributeGoalReq request = new SavingsGoalController.ContributeGoalReq(
                                new BigDecimal("100.00"));

                // when and then
                mockMvc.perform(post("/api/goals/{id}/contribute", goalId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isUnauthorized());

                verify(savingsGoalService, never()).contributeSavingsGoal(anyLong(), anyLong(), any(BigDecimal.class));
        }

        @Test
        void testDeleteSavingsGoalUnauthorized() throws Exception {
                // when and then
                mockMvc.perform(delete("/api/goals/1"))
                                .andExpect(status().isUnauthorized());

                verify(savingsGoalService, never()).deleteSavingsGoal(anyLong(), anyLong());
        }

        @Test
        @WithMockUser
        void testCreateSavingsGoalMalformedJson() throws Exception {
                // when and then
                mockMvc.perform(post("/api/goals")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{invalid json"))
                                .andExpect(status().isBadRequest());

                verify(savingsGoalService, never()).createSavingsGoal(anyLong(), anyString(), anyString(),
                                any(BigDecimal.class), any(LocalDate.class));
        }

        @Test
        @WithMockUser
        void testUpdateSavingsGoalWithInvalidId() throws Exception {
                // Given
                String invalidId = "invalid";
                SavingsGoalController.CreateOrUpdateGoalReq request = new SavingsGoalController.CreateOrUpdateGoalReq(
                                "Test Goal", "Description",
                                new BigDecimal("1000.00"), LocalDate.now().plusDays(30));

                // when and then
                mockMvc.perform(put("/api/goals/{id}", invalidId)
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(savingsGoalService, never()).updateSavingsGoal(anyLong(), anyLong(), anyString(), anyString(),
                                any(BigDecimal.class), any(LocalDate.class));
        }

        @Test
        @WithMockUser
        void testContributeSavingsGoalWithInvalidId() throws Exception {
                // Given
                String invalidId = "invalid";
                SavingsGoalController.ContributeGoalReq request = new SavingsGoalController.ContributeGoalReq(
                                new BigDecimal("100.00"));

                // when and then
                mockMvc.perform(post("/api/goals/{id}/contribute", invalidId)
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(savingsGoalService, never()).contributeSavingsGoal(anyLong(), anyLong(), any(BigDecimal.class));
        }

        @Test
        @WithMockUser
        void testDeleteSavingsGoalWithInvalidId() throws Exception {
                // Given
                String invalidId = "invalid";

                // when and then
                mockMvc.perform(delete("/api/goals/{id}", invalidId)
                                .with(csrf())
                                .with(user("testuser")))
                                .andExpect(status().isBadRequest());

                verify(savingsGoalService, never()).deleteSavingsGoal(anyLong(), anyLong());
        }

        @Test
        @WithMockUser
        void testCreateSavingsGoalWithInvalidData() throws Exception {
                // Given
                String invalidGoal = "";

                // when and then
                mockMvc.perform(post("/api/goals")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(invalidGoal)))
                                .andExpect(status().isBadRequest());
        }
}