package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.TransactionDTO;
import au.edu.sydney.uni.trackerbackend.model.Transaction;
import au.edu.sydney.uni.trackerbackend.repository.TransactionRepository;
import au.edu.sydney.uni.trackerbackend.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    @Autowired
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping()
    public ResponseEntity<List<TransactionDTO>> getAllTransactions(@AuthenticationPrincipal(expression = "id") long userId) {
        List<TransactionDTO> transList = transactionService.getAllTransactions(userId);
        return ResponseEntity.ok(transList);
    }

    @PostMapping()
    public ResponseEntity<TransactionDTO> create(@AuthenticationPrincipal(expression = "id") long userId, @RequestBody CreateTransactionRequest request) {
        TransactionDTO trans = transactionService.createTransaction(userId, request.categoryId, request.date, request.amount, request.note);
        return ResponseEntity.ok(trans);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal(expression = "id") long userId, @PathVariable Long id) {
        transactionService.deleteTransaction(userId, id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionDTO> update(@AuthenticationPrincipal(expression = "id") long userId, @PathVariable Long id, @RequestBody CreateTransactionRequest request) {
        TransactionDTO trans = transactionService.updateTransaction(id, userId, request.categoryId, request.date, request.amount, request.note);
        return ResponseEntity.ok(trans);
    }

    public static class CreateTransactionRequest {
        public Long categoryId;
        public LocalDate date;
        public BigDecimal amount;
        public String note;
    }
}
