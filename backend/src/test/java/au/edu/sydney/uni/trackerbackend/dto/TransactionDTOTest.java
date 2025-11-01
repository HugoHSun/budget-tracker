package au.edu.sydney.uni.trackerbackend.dto;

import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.model.Transaction;
import au.edu.sydney.uni.trackerbackend.model.User;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class TransactionDTOTest {

    // @Test
    // void testTransactionDTOConstructorFromTransaction() {
    // // Given
    // User user = new User();
    // Category category = new Category();
    // LocalDate date = LocalDate.of(2023, 10, 15);
    // BigDecimal amount = new BigDecimal("50.00");
    // String note = "Lunch expense";

    // Transaction transaction = new Transaction(user, category, date, amount,
    // note);

    // // When
    // TransactionDTO dto = new TransactionDTO(transaction);

    // // Then
    // assertEquals(transaction.getId(), dto.getId());
    // assertEquals(amount, dto.getAmount());
    // assertEquals(date, dto.getDate());
    // assertEquals(category, dto.getCategory());
    // assertEquals(note, dto.getNote());
    // }

    // @Test
    // void testTransactionDTOWithNullNote() {
    // // Given
    // User user = new User();
    // Category category = new Category();
    // LocalDate date = LocalDate.now();
    // BigDecimal amount = new BigDecimal("25.00");

    // Transaction transaction = new Transaction(user, category, date, amount,
    // null);

    // // When
    // TransactionDTO dto = new TransactionDTO(transaction);

    // // Then
    // assertEquals(transaction.getId(), dto.getId());
    // assertEquals(amount, dto.getAmount());
    // assertEquals(date, dto.getDate());
    // assertEquals(category, dto.getCategory());
    // assertNull(dto.getNote());
    // }

    @Test
    void testTransactionDTOGetters() {
        // Given
        User user = new User();
        Category category = new Category();
        LocalDate date = LocalDate.of(2023, 12, 25);
        BigDecimal amount = new BigDecimal("100.50");
        String note = "Christmas shopping";

        Transaction transaction = new Transaction(user, category, date, amount, note);

        // When
        TransactionDTO dto = new TransactionDTO(transaction);

        // Then
        assertEquals(transaction.getId(), dto.getId());
        assertNotNull(dto.getAmount());
        assertNotNull(dto.getDate());
        assertNotNull(dto.getCategory());
        assertNotNull(dto.getNote());
    }
}