package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter @Setter @NoArgsConstructor
public class Transaction extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Category category;

    @Column(nullable = false)
    private LocalDate date;

    // Positive for expense, negative for income (if ever needed)
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    private String note;

    public Transaction(User user, Category category, LocalDate date, BigDecimal amount, String note) {
        this.user = user;
        this.category = category;
        this.date = date;
        this.amount = amount;
        this.note = note;
    }
}
