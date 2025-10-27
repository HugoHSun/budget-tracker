package au.edu.sydney.uni.trackerbackend.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void testTransactionConstructorWithAllParameters() {
        // Given
        User user = new User();
        Category category = new Category();
        LocalDate date = LocalDate.of(2023, 10, 15);
        BigDecimal amount = new BigDecimal("50.00");
        String note = "Lunch expense";

        // When
        Transaction transaction = new Transaction(user, category, date, amount, note);

        // Then
        assertEquals(user, transaction.getUser());
        assertEquals(category, transaction.getCategory());
        assertEquals(date, transaction.getDate());
        assertEquals(amount, transaction.getAmount());
        assertEquals(note, transaction.getNote());
    }

    @Test
    void testTransactionNoArgsConstructor() {
        // When
        Transaction transaction = new Transaction();

        // Then
        assertNotNull(transaction);
    }

    @Test
    void testTransactionSettersAndGetters() {
        // Given
        Transaction transaction = new Transaction();
        User user = new User();
        Category category = new Category();
        LocalDate date = LocalDate.of(2023, 12, 25);
        BigDecimal amount = new BigDecimal("100.50");
        String note = "Christmas shopping";

        // When
        transaction.setUser(user);
        transaction.setCategory(category);
        transaction.setDate(date);
        transaction.setAmount(amount);
        transaction.setNote(note);

        // Then
        assertEquals(user, transaction.getUser());
        assertEquals(category, transaction.getCategory());
        assertEquals(date, transaction.getDate());
        assertEquals(amount, transaction.getAmount());
        assertEquals(note, transaction.getNote());
    }

    @Test
    void testTransactionWithNullNote() {
        // Given
        User user = new User();
        Category category = new Category();
        LocalDate date = LocalDate.now();
        BigDecimal amount = new BigDecimal("25.00");

        // When
        Transaction transaction = new Transaction(user, category, date, amount, null);

        // Then
        assertNull(transaction.getNote());
    }

    @Test
    void testTransactionWithNegativeAmount() {
        // Given
        User user = new User();
        Category category = new Category();
        LocalDate date = LocalDate.now();
        BigDecimal amount = new BigDecimal("-15.00");
        String note = "Refund";

        // When
        Transaction transaction = new Transaction(user, category, date, amount, note);

        // Then
        assertEquals(amount, transaction.getAmount());
    }

    @Test
    void testTransactionInheritanceFromBaseModel() {
        // Given
        Transaction transaction = new Transaction();

        // Then
        assertInstanceOf(BaseModel.class, transaction);
    }
}