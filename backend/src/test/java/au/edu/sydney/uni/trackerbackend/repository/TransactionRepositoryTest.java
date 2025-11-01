package au.edu.sydney.uni.trackerbackend.repository;

import au.edu.sydney.uni.trackerbackend.model.Transaction;
import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@TestPropertySource(locations = "classpath:application-test.properties")
class TransactionRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TransactionRepository transactionRepository;

    private User testUser;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setEmail("test@example.com");
        testUser.setPasswordHash("hashedPassword");
        testUser = entityManager.persistAndFlush(testUser);

        testCategory = new Category();
        testCategory.setName("Test Category");
        testCategory.setIcon("test-icon");
        testCategory.setUser(testUser);
        testCategory = entityManager.persistAndFlush(testCategory);
    }

    // @Test
    // void testSaveTransaction() {
    // Transaction transaction = new Transaction();
    // transaction.setNote("Test Transaction");
    // transaction.setAmount(new BigDecimal("100.00"));
    // transaction.setDate(LocalDate.now());
    // transaction.setUser(testUser);
    // transaction.setCategory(testCategory);

    // Transaction saved = transactionRepository.save(transaction);

    // assertNotNull(saved.getId());
    // assertEquals("Test Transaction", saved.getNote());
    // assertEquals(new BigDecimal("100.00"), saved.getAmount());
    // assertEquals(testUser.getId(), saved.getUser().getId());
    // assertEquals(testCategory.getId(), saved.getCategory().getId());
    // }

    // @Test
    // void testFindByUser() {
    // Transaction transaction1 = new Transaction();
    // transaction1.setNote("Transaction 1");
    // transaction1.setAmount(new BigDecimal("50.00"));
    // transaction1.setDate(LocalDate.now());
    // transaction1.setUser(testUser);
    // transaction1.setCategory(testCategory);
    // entityManager.persistAndFlush(transaction1);

    // Transaction transaction2 = new Transaction();
    // transaction2.setNote("Transaction 2");
    // transaction2.setAmount(new BigDecimal("75.00"));
    // transaction2.setDate(LocalDate.now());
    // transaction2.setUser(testUser);
    // transaction2.setCategory(testCategory);
    // entityManager.persistAndFlush(transaction2);

    // List<Transaction> transactions =
    // transactionRepository.findByUser(Optional.of(testUser));

    // assertEquals(2, transactions.size());
    // assertTrue(transactions.stream().anyMatch(t -> "Transaction
    // 1".equals(t.getNote())));
    // assertTrue(transactions.stream().anyMatch(t -> "Transaction
    // 2".equals(t.getNote())));
    // }

    // @Test
    // void testDeleteTransaction() {
    // Transaction transaction = new Transaction();
    // transaction.setNote("To Delete");
    // transaction.setAmount(new BigDecimal("25.00"));
    // transaction.setDate(LocalDate.now());
    // transaction.setUser(testUser);
    // transaction.setCategory(testCategory);
    // transaction = entityManager.persistAndFlush(transaction);

    // transactionRepository.deleteById(transaction.getId());
    // entityManager.flush();

    // assertFalse(transactionRepository.findById(transaction.getId()).isPresent());
    // }

    // @Test
    // void testFindByUserIdAndId() {
    // Transaction transaction = new Transaction();
    // transaction.setNote("Find Me");
    // transaction.setAmount(new BigDecimal("100.00"));
    // transaction.setDate(LocalDate.now());
    // transaction.setUser(testUser);
    // transaction.setCategory(testCategory);
    // transaction = entityManager.persistAndFlush(transaction);

    // Optional<Transaction> found =
    // transactionRepository.findByUserIdAndId(testUser.getId(),
    // transaction.getId());

    // assertTrue(found.isPresent());
    // assertEquals("Find Me", found.get().getNote());
    // assertEquals(testUser.getId(), found.get().getUser().getId());
    // }

    // @Test
    // void testFindByUserEmpty() {
    // User nonExistentUser = new User();
    // nonExistentUser.setEmail("nonexistent@example.com");
    // nonExistentUser.setFirstName("Non");
    // nonExistentUser.setLastName("Existent");
    // nonExistentUser.setPasswordHash("hash");

    // List<Transaction> transactions =
    // transactionRepository.findByUser(Optional.of(nonExistentUser));
    // assertTrue(transactions.isEmpty());
    // }

    // @Test
    // void testFindByUserIdAndIdNotFound() {
    // Optional<Transaction> found = transactionRepository.findByUserIdAndId(99999L,
    // 99999L);
    // assertFalse(found.isPresent());
    // }
}