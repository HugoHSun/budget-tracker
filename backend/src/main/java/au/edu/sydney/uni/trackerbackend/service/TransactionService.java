package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.TransactionDTO;
import au.edu.sydney.uni.trackerbackend.errors.NegativeAmountException;
import au.edu.sydney.uni.trackerbackend.errors.TransactionNotFound;
import au.edu.sydney.uni.trackerbackend.model.Transaction;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.repository.TransactionRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.websocket.NotificationService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class TransactionService {
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final MonthlyBudgetService monthlyBudgetService;
    private final NotificationService notificationService;
    @Autowired
    public TransactionService(UserRepository userRepository,
                              CategoryRepository categoryRepository,
                              TransactionRepository transactionRepository,
                              MonthlyBudgetService monthlyBudgetService,
                              NotificationService notificationService) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.monthlyBudgetService = monthlyBudgetService;
        this.notificationService = notificationService;
    }

    @Transactional
    public TransactionDTO createTransaction(Long userId, Long categoryId, LocalDate date, BigDecimal amount, String note) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegativeAmountException("Amount must be greater than zero");
        }

        Transaction transaction = new Transaction(userRepository.getReferenceById(userId), categoryRepository.getReferenceById(categoryId), date, amount, note);
        transaction = transactionRepository.save(transaction);

        final boolean alertsChanged = monthlyBudgetService.refreshBudgetAlertsForTransaction(userId, date, categoryId);
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifyTransactionUpdate(userId);
                    notificationService.notifyBudgetsUpdate(userId);
                    if (alertsChanged) {
                        notificationService.notifyAlertsChanged(userId);
                    }
                }
            }
        );
        return new TransactionDTO(transaction);
    }

    @Transactional
    public List<TransactionDTO> getAllTransactions(Long userId) {
        List<Transaction> transList = transactionRepository.findByUser(userRepository.findById(userId));
        return transList.stream()
            .map(TransactionDTO::new).toList();
    }

    @Transactional
    public void deleteTransaction(Long userId, Long transactionId) {
        //Check if userId matches:
        Transaction transaction = transactionRepository.findByUserIdAndId(userId, transactionId)
            .orElseThrow(() -> new TransactionNotFound(
                "Transaction " + transactionId + " not found for user " + userId));

        LocalDate previousDate = transaction.getDate();
        Long previousCategoryId = transaction.getCategory().getId();

        transactionRepository.delete(transaction);
        final boolean alertsChanged = monthlyBudgetService.refreshBudgetAlertsForTransaction(userId, previousDate, previousCategoryId);
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifyTransactionUpdate(userId);
                    notificationService.notifyBudgetsUpdate(userId);
                    if (alertsChanged) {
                        notificationService.notifyAlertsChanged(userId);
                    }
                }
            }
        );
    }

    @Transactional
    public TransactionDTO updateTransaction(Long transactionId, Long userId, Long categoryId, LocalDate date, BigDecimal amount, String note) {
        //Check if userId matches:
        Transaction transaction = transactionRepository.findByUserIdAndId(userId, transactionId)
            .orElseThrow(() -> new TransactionNotFound(
                "Transaction " + transactionId + " not found for user " + userId));

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegativeAmountException("Amount must be greater than zero");
        }

        LocalDate previousDate = transaction.getDate();
        Long previousCategoryId = transaction.getCategory().getId();

        //update fields:
        transaction.setCategory(categoryRepository.getReferenceById(categoryId));
        transaction.setDate(date);
        transaction.setAmount(amount);
        transaction.setNote(note);

        transaction = transactionRepository.save(transaction);
        boolean alertsChanged = monthlyBudgetService.refreshBudgetAlertsForTransaction(userId, date, categoryId);
        if (!previousDate.equals(date) || !Objects.equals(previousCategoryId, categoryId)) {
            alertsChanged |= monthlyBudgetService.refreshBudgetAlertsForTransaction(userId, previousDate, previousCategoryId);
        }
        final boolean alertsChangedFinal = alertsChanged;
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notificationService.notifyTransactionUpdate(userId);
                    notificationService.notifyBudgetsUpdate(userId);
                    if (alertsChangedFinal) {
                        notificationService.notifyAlertsChanged(userId);
                    }
                }
            }
        );
        return new TransactionDTO(transaction);
    }
}
