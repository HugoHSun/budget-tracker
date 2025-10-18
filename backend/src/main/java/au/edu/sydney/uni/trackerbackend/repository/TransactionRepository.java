package au.edu.sydney.uni.trackerbackend.repository;

import au.edu.sydney.uni.trackerbackend.model.Transaction;
import au.edu.sydney.uni.trackerbackend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUser(Optional<User> user);

    Optional<Transaction> findByUserIdAndId(Long userId, Long id);

    @Query("""
        select coalesce(sum(t.amount), 0)
          from Transaction t
         where t.user.id = :userId
           and t.date >= :start
           and t.date < :end
    """)
    BigDecimal sumByUserAndDateRange(@Param("userId") Long userId,
                                     @Param("start") LocalDate start,
                                     @Param("end") LocalDate end);

    @Query("""
        select coalesce(sum(t.amount), 0)
          from Transaction t
         where t.user.id = :userId
           and t.category.id = :categoryId
           and t.date >= :start
           and t.date < :end
    """)
    BigDecimal sumByUserAndCategoryAndDateRange(@Param("userId") Long userId,
                                                @Param("categoryId") Long categoryId,
                                                @Param("start") LocalDate start,
                                                @Param("end") LocalDate end);

    default BigDecimal sumByUserAndMonth(Long userId, YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.plusMonths(1).atDay(1);
        return sumByUserAndDateRange(userId, start, end);
    }

    default BigDecimal sumByUserAndCategoryAndMonth(Long userId, Long categoryId, YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.plusMonths(1).atDay(1);
        return sumByUserAndCategoryAndDateRange(userId, categoryId, start, end);
    }
}
