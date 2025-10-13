package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.TransactionDTO;
import au.edu.sydney.uni.trackerbackend.service.TransactionService;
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

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionService transactionService;

    @Test
    @WithMockUser
    void testGetAllTransactions() throws Exception {
        // Given
        TransactionDTO dto1 = mock(TransactionDTO.class);
        when(dto1.getId()).thenReturn(1L);
        when(dto1.getAmount()).thenReturn(new BigDecimal("50.00"));

        List<TransactionDTO> transactions = Arrays.asList(dto1);
        when(transactionService.getAllTransactions(anyLong())).thenReturn(transactions);

        // When & Then
        mockMvc.perform(get("/api/transactions")
                .with(user("testuser")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser
    void testCreateTransaction() throws Exception {
        // Given
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();
        request.categoryId = 1L;
        request.date = LocalDate.now();
        request.amount = new BigDecimal("25.50");
        request.note = "Test transaction";

        TransactionDTO responseDto = mock(TransactionDTO.class);
        when(responseDto.getId()).thenReturn(1L);
        when(responseDto.getAmount()).thenReturn(request.amount);

        when(transactionService.createTransaction(anyLong(), eq(1L), any(LocalDate.class), any(BigDecimal.class),
                eq("Test transaction")))
                .thenReturn(responseDto);

        // When & Then
        mockMvc.perform(post("/api/transactions")
                .with(csrf())
                .with(user("testuser"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void testUpdateTransaction() throws Exception {
        // Given
        Long transactionId = 1L;
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();
        request.categoryId = 2L;
        request.date = LocalDate.now();
        request.amount = new BigDecimal("75.00");
        request.note = "Updated transaction";

        TransactionDTO responseDto = mock(TransactionDTO.class);
        when(responseDto.getId()).thenReturn(transactionId);

        when(transactionService.updateTransaction(eq(transactionId), anyLong(), eq(2L), any(LocalDate.class),
                any(BigDecimal.class), eq("Updated transaction")))
                .thenReturn(responseDto);

        // When & Then
        mockMvc.perform(put("/api/transactions/{id}", transactionId)
                .with(csrf())
                .with(user("testuser"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void testDeleteTransaction() throws Exception {
        // Given
        Long transactionId = 1L;
        doNothing().when(transactionService).deleteTransaction(anyLong(), eq(transactionId));

        // When & Then
        mockMvc.perform(delete("/api/transactions/{id}", transactionId)
                .with(csrf())
                .with(user("testuser")))
                .andExpect(status().isNoContent());

        verify(transactionService).deleteTransaction(anyLong(), eq(transactionId));
    }

    @Test
    void testGetAllTransactionsUnauthorized() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isUnauthorized());
    }
}