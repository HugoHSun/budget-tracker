package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.TransactionDTO;
import au.edu.sydney.uni.trackerbackend.errors.NegativeAmountException;
import au.edu.sydney.uni.trackerbackend.errors.TransactionNotFound;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.model.Transaction;
import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.repository.TransactionRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Test
    void testCreateTransaction_NullInputs() {
        assertThrows(NullPointerException.class,
                () -> transactionService.createTransaction(null, null, null, null, null));
    }

    @Test
    void testGetAllTransactions_NullUser() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(NullPointerException.class, () -> transactionService.getAllTransactions(1L));
    }

    @Test
    void testDeleteTransaction_NullInputs() {
        assertThrows(NullPointerException.class, () -> transactionService.deleteTransaction(null, null));
    }

    @Test
    void testUpdateTransaction_NullInputs() {
        assertThrows(NullPointerException.class,
                () -> transactionService.updateTransaction(null, null, null, null, null, null));
    }

    @Test
    void testUpdateTransaction_CategoryNotFound() {
        Long transactionId = 1L;
        Long userId = 1L;
        Long categoryId = 2L;
        LocalDate date = LocalDate.now();
        BigDecimal amount = new BigDecimal("10.00");
        String note = "note";
        when(transactionRepository.findByUserIdAndId(userId, transactionId)).thenReturn(Optional.of(testTransaction));
        when(categoryRepository.getReferenceById(categoryId)).thenThrow(new RuntimeException("Category not found"));
        assertThrows(RuntimeException.class,
                () -> transactionService.updateTransaction(transactionId, userId, categoryId, date, amount, note));
    }

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private MonthlyBudgetService monthlyBudgetService;

    @InjectMocks
    private TransactionService transactionService;

    private User testUser;
    private Category testCategory;
    private Transaction testTransaction;

    @BeforeEach
    void setUp() {
        testUser = new User("test@example.com", "John", "Doe", "USD", "hashedPassword");
        testCategory = new Category(testUser, "Food", "🍕", true);
        testTransaction = new Transaction(testUser, testCategory, LocalDate.now(), new BigDecimal("50.00"),
                "Test transaction");
    }

    @Test
    void testCreateTransactionSuccess() {
        // Given
        Long userId = 1L;
        Long categoryId = 1L;
        LocalDate date = LocalDate.now();
        BigDecimal amount = new BigDecimal("25.50");
        String note = "Lunch";

        when(userRepository.getReferenceById(userId)).thenReturn(testUser);
        when(categoryRepository.getReferenceById(categoryId)).thenReturn(testCategory);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);

        try (MockedStatic<TransactionSynchronizationManager> mockTxManager = mockStatic(
                TransactionSynchronizationManager.class)) {
            // When
            TransactionDTO result = transactionService.createTransaction(userId, categoryId, date, amount, note);

            // Then
            assertNotNull(result);
            assertEquals(testTransaction.getAmount(), result.getAmount());
            assertEquals(testTransaction.getDate(), result.getDate());
            verify(transactionRepository).save(any(Transaction.class));
            mockTxManager.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testCreateTransactionWithNegativeAmount() {
        // Given
        Long userId = 1L;
        Long categoryId = 1L;
        LocalDate date = LocalDate.now();
        BigDecimal amount = new BigDecimal("-10.00");
        String note = "Invalid transaction";

        // when and then
        NegativeAmountException exception = assertThrows(NegativeAmountException.class,
                () -> transactionService.createTransaction(userId, categoryId, date, amount, note));
        assertEquals("Amount must be greater than zero", exception.getMessage());
    }

    @Test
    void testCreateTransactionWithZeroAmount() {
        // Given
        Long userId = 1L;
        Long categoryId = 1L;
        LocalDate date = LocalDate.now();
        BigDecimal amount = BigDecimal.ZERO;
        String note = "Zero amount";

        // when and then
        NegativeAmountException exception = assertThrows(NegativeAmountException.class,
                () -> transactionService.createTransaction(userId, categoryId, date, amount, note));
        assertEquals("Amount must be greater than zero", exception.getMessage());
    }

    @Test
    void testGetAllTransactions() {
        // Given
        Long userId = 1L;
        List<Transaction> transactions = Arrays.asList(testTransaction);

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(transactionRepository.findByUser(Optional.of(testUser))).thenReturn(transactions);

        // When
        List<TransactionDTO> result = transactionService.getAllTransactions(userId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testTransaction.getAmount(), result.get(0).getAmount());
    }

    @Test
    void testDeleteTransactionSuccess() {
        // Given
        Long userId = 1L;
        Long transactionId = 1L;

        when(transactionRepository.findByUserIdAndId(userId, transactionId))
                .thenReturn(Optional.of(testTransaction));

        try (MockedStatic<TransactionSynchronizationManager> mockTxManager = mockStatic(
                TransactionSynchronizationManager.class)) {
            // When
            transactionService.deleteTransaction(userId, transactionId);

            // Then
            verify(transactionRepository).delete(testTransaction);
            mockTxManager.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testDeleteTransactionNotFound() {
        // Given
        Long userId = 1L;
        Long transactionId = 999L;

        when(transactionRepository.findByUserIdAndId(userId, transactionId))
                .thenReturn(Optional.empty());

        // when and then
        TransactionNotFound exception = assertThrows(TransactionNotFound.class,
                () -> transactionService.deleteTransaction(userId, transactionId));
        assertTrue(exception.getMessage().contains("Transaction 999 not found for user 1"));
    }

    @Test
    void testUpdateTransactionSuccess() {
        // Given
        Long transactionId = 1L;
        Long userId = 1L;
        Long categoryId = 2L;
        LocalDate date = LocalDate.now().plusDays(1);
        BigDecimal amount = new BigDecimal("75.00");
        String note = "Updated transaction";

        when(transactionRepository.findByUserIdAndId(userId, transactionId))
                .thenReturn(Optional.of(testTransaction));
        when(categoryRepository.getReferenceById(categoryId)).thenReturn(testCategory);
        when(transactionRepository.save(testTransaction)).thenReturn(testTransaction);

        try (MockedStatic<TransactionSynchronizationManager> mockTxManager = mockStatic(
                TransactionSynchronizationManager.class)) {
            // When
            TransactionDTO result = transactionService.updateTransaction(transactionId, userId, categoryId, date,
                    amount, note);

            // Then
            assertNotNull(result);
            assertEquals(amount, testTransaction.getAmount());
            assertEquals(date, testTransaction.getDate());
            assertEquals(note, testTransaction.getNote());
            verify(transactionRepository).save(testTransaction);
            mockTxManager.verify(() -> TransactionSynchronizationManager.registerSynchronization(any()));
        }
    }

    @Test
    void testUpdateTransactionWithNegativeAmount() {
        // Given
        Long transactionId = 1L;
        Long userId = 1L;
        Long categoryId = 1L;
        LocalDate date = LocalDate.now();
        BigDecimal amount = new BigDecimal("-25.00");
        String note = "Invalid update";

        when(transactionRepository.findByUserIdAndId(userId, transactionId))
                .thenReturn(Optional.of(testTransaction));

        // when and then
        NegativeAmountException exception = assertThrows(NegativeAmountException.class,
                () -> transactionService.updateTransaction(transactionId, userId, categoryId, date, amount, note));
        assertEquals("Amount must be greater than zero", exception.getMessage());
    }

    @Test
    void testUpdateTransactionNotFound() {
        // Given
        Long transactionId = 999L;
        Long userId = 1L;
        Long categoryId = 1L;
        LocalDate date = LocalDate.now();
        BigDecimal amount = new BigDecimal("50.00");
        String note = "Update attempt";

        when(transactionRepository.findByUserIdAndId(userId, transactionId))
                .thenReturn(Optional.empty());

        // when and then
        TransactionNotFound exception = assertThrows(TransactionNotFound.class,
                () -> transactionService.updateTransaction(transactionId, userId, categoryId, date, amount, note));
        assertTrue(exception.getMessage().contains("Transaction 999 not found for user 1"));
    }
}