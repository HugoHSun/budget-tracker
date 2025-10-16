package au.edu.sydney.uni.trackerbackend.dto;

import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.model.Transaction;
import au.edu.sydney.uni.trackerbackend.model.User;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
public class TransactionDTO {
    private Long id;
    private BigDecimal amount;
//    private User user;
    private LocalDate date;
    private CategoryRes category;

    private String note;

    public TransactionDTO(Transaction transaction) {
        this.id = transaction.getId();
        this.amount = transaction.getAmount();
//        this.user = transaction.getUser();
        this.date = transaction.getDate();

        Category cat = transaction.getCategory();
        if (cat != null) {
            this.category = new CategoryRes(cat.getId(), cat.getName(), cat.getIcon(), cat.getUser() == null, cat.isActive());
        }
        
        this.note = transaction.getNote();
    }
}
