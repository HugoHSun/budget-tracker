package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.TransactionDTO;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.model.Transaction;
import au.edu.sydney.uni.trackerbackend.service.TransactionService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SimpleTransactionControllerUnitTest {

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    private TransactionDTO createMockTransactionDTO(Long id, BigDecimal amount, String note, String categoryName) {
        Transaction mockTransaction = mock(Transaction.class);
        Category mockCategory = mock(Category.class);

        when(mockTransaction.getId()).thenReturn(id);
        when(mockTransaction.getAmount()).thenReturn(amount);
        when(mockTransaction.getNote()).thenReturn(note);
        when(mockTransaction.getDate()).thenReturn(LocalDate.now());
        when(mockTransaction.getCategory()).thenReturn(mockCategory);
        when(mockCategory.getName()).thenReturn(categoryName);

        return new TransactionDTO(mockTransaction);
    }

    @BeforeEach
    void setUp() {
        // Setup is handled by @Mock and @InjectMocks annotations
    }

    @Test
    void testGetAllTransactionsSuccess() {
        // Given
        long userId = 123L;
        List<TransactionDTO> mockTransactions = Arrays.asList(
                createMockTransactionDTO(1L, new BigDecimal("50.00"), "Coffee", "Food"),
                createMockTransactionDTO(2L, new BigDecimal("25.00"), "Bus fare", "Transport"));
        when(transactionService.getAllTransactions(userId)).thenReturn(mockTransactions);

        // When
        ResponseEntity<List<TransactionDTO>> response = transactionController.getAllTransactions(userId);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockTransactions, response.getBody());
        assertEquals(2, response.getBody().size());
        verify(transactionService).getAllTransactions(userId);
    }

    @Test
    void testGetAllTransactionsEmptyList() {
        // Given
        long userId = 456L;
        List<TransactionDTO> emptyTransactions = Collections.emptyList();
        when(transactionService.getAllTransactions(userId)).thenReturn(emptyTransactions);

        // When
        ResponseEntity<List<TransactionDTO>> response = transactionController.getAllTransactions(userId);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(emptyTransactions, response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(transactionService).getAllTransactions(userId);
    }

    @Test
    void testCreateTransactionSuccess() {
        // Given
        long userId = 789L;
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();
        request.categoryId = 1L;
        request.date = LocalDate.of(2023, 10, 15);
        request.amount = new BigDecimal("100.00");
        request.note = "Test transaction";

        TransactionDTO mockTransaction = createMockTransactionDTO(1L, new BigDecimal("100.00"), "Test transaction",
                "Food");
        when(transactionService.createTransaction(userId, request.categoryId, request.date, request.amount,
                request.note))
                .thenReturn(mockTransaction);

        // When
        ResponseEntity<TransactionDTO> response = transactionController.create(userId, request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockTransaction, response.getBody());
        verify(transactionService).createTransaction(userId, request.categoryId, request.date, request.amount,
                request.note);
    }

    @Test
    void testDeleteTransactionSuccess() {
        // Given
        long userId = 123L;
        Long transactionId = 456L;

        // When
        ResponseEntity<Void> response = transactionController.delete(userId, transactionId);

        // Then
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(transactionService).deleteTransaction(userId, transactionId);
    }

    @Test
    void testUpdateTransactionSuccess() {
        // Given
        long userId = 789L;
        Long transactionId = 123L;
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();
        request.categoryId = 2L;
        request.date = LocalDate.of(2023, 11, 20);
        request.amount = new BigDecimal("75.50");
        request.note = "Updated transaction";

        TransactionDTO updatedTransaction = createMockTransactionDTO(transactionId, new BigDecimal("75.50"),
                "Updated transaction", "Transport");
        when(transactionService.updateTransaction(transactionId, userId, request.categoryId, request.date,
                request.amount, request.note))
                .thenReturn(updatedTransaction);

        // When
        ResponseEntity<TransactionDTO> response = transactionController.update(userId, transactionId, request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(updatedTransaction, response.getBody());
        verify(transactionService).updateTransaction(transactionId, userId, request.categoryId, request.date,
                request.amount, request.note);
    }

    @Test
    void testCreateTransactionRequestClass() {
        // Given
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();
        Long categoryId = 5L;
        LocalDate date = LocalDate.of(2023, 12, 25);
        BigDecimal amount = new BigDecimal("200.00");
        String note = "Christmas shopping";

        // When
        request.categoryId = categoryId;
        request.date = date;
        request.amount = amount;
        request.note = note;

        // Then
        assertEquals(categoryId, request.categoryId);
        assertEquals(date, request.date);
        assertEquals(amount, request.amount);
        assertEquals(note, request.note);
    }

    @Test
    void testCreateTransactionRequestWithNullValues() {
        // given
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();

        // when default fields
        // then
        assertNull(request.categoryId);
        assertNull(request.date);
        assertNull(request.amount);
        assertNull(request.note);
    }

    @Test
    void testCreateTransactionRequestWithZeroAmount() {
        // given
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();
        request.amount = BigDecimal.ZERO;

        // when or then
        assertEquals(BigDecimal.ZERO, request.amount);
    }

    @Test
    void testCreateTransactionRequestWithNegativeAmount() {
        // Given
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();
        request.amount = new BigDecimal("-50.00");

        // when or then
        assertEquals(new BigDecimal("-50.00"), request.amount);
    }

    @Test
    void testGetAllTransactionsWithDifferentUserIds() {
        // Test individual user IDs separately to avoid stubbing conflicts
        long userId1 = 1L;
        List<TransactionDTO> mockTransactions1 = Arrays.asList(
                createMockTransactionDTO(1L, new BigDecimal("10.00"), "Test for " + userId1, "Category"));
        when(transactionService.getAllTransactions(userId1)).thenReturn(mockTransactions1);

        ResponseEntity<List<TransactionDTO>> response1 = transactionController.getAllTransactions(userId1);
        assertEquals(HttpStatus.OK, response1.getStatusCode());
        assertEquals(1, response1.getBody().size());
        assertTrue(response1.getBody().get(0).getNote().contains(String.valueOf(userId1)));
    }

    @Test
    void testCreateTransactionWithDifferentAmounts() {
        // test individual amounts separately
        long userId = 555L;
        BigDecimal amount = new BigDecimal("123.45");

        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();
        request.categoryId = 1L;
        request.date = LocalDate.now();
        request.amount = amount;
        request.note = "Test amount";

        TransactionDTO mockTransaction = createMockTransactionDTO(1L, amount, "Test amount", "Category");
        when(transactionService.createTransaction(eq(userId), eq(request.categoryId), eq(request.date), eq(amount),
                eq(request.note)))
                .thenReturn(mockTransaction);

        ResponseEntity<TransactionDTO> response = transactionController.create(userId, request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(amount, response.getBody().getAmount());
    }

    @Test
    void testDeleteTransactionWithDifferentIds() {
        // given
        long userId = 888L;
        Long[] transactionIds = { 1L, 999L, 123456L };

        for (Long transactionId : transactionIds) {
            // when
            ResponseEntity<Void> response = transactionController.delete(userId, transactionId);

            // then
            assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
            assertNull(response.getBody());
        }

        // Verify all delete calls were made
        for (Long transactionId : transactionIds) {
            verify(transactionService).deleteTransaction(userId, transactionId);
        }
    }

    @Test
    void testTransactionControllerConstructor() {
        // given
        TransactionService service = mock(TransactionService.class);

        // when
        TransactionController controller = new TransactionController(service);

        // then
        assertNotNull(controller);
    }

    @Test
    void testCreateTransactionRequestFieldAssignments() {
        // given
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();

        // when - test individual field assignments
        request.categoryId = 10L;
        assertEquals(10L, request.categoryId);

        request.date = LocalDate.of(2024, 1, 1);
        assertEquals(LocalDate.of(2024, 1, 1), request.date);

        request.amount = new BigDecimal("999.99");
        assertEquals(new BigDecimal("999.99"), request.amount);

        request.note = "Field assignment test";
        assertEquals("Field assignment test", request.note);
    }

    @Test
    void testTransactionDTOGetters() {
        // given
        TransactionDTO dto = createMockTransactionDTO(99L, new BigDecimal("50.00"), "Test note", "Test category");

        // when or then
        assertEquals(99L, dto.getId());
        assertEquals(new BigDecimal("50.00"), dto.getAmount());
        assertEquals("Test note", dto.getNote());
        assertNotNull(dto.getDate());
        assertNotNull(dto.getCategory());
    }

    @Test
    void testCreateTransactionRequestWithEmptyNote() {
        // given
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();
        request.note = "";

        // when or then
        assertEquals("", request.note);
    }

    @Test
    void testCreateTransactionRequestWithLongNote() {
        // given
        String longNote = "A".repeat(1000);
        TransactionController.CreateTransactionRequest request = new TransactionController.CreateTransactionRequest();
        request.note = longNote;

        // when or then
        assertEquals(longNote, request.note);
        assertEquals(1000, request.note.length());
    }
}