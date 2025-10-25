package au.edu.sydney.uni.trackerbackend.repository;

import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    @Query("""
            select new au.edu.sydney.uni.trackerbackend.dto.CategoryRes(
                c.id,
                c.name,
                c.icon,
                (c.user is null),
                c.isActive
            )
            from Category c
            where c.isActive = true
              and (c.user.id = :userId or c.user is null)
            order by c.name asc
            """)
    List<CategoryRes> findVisibleActiveCategoryViews(@Param("userId") Long userId);

    @Query("""
            select new au.edu.sydney.uni.trackerbackend.dto.CategoryRes(
                c.id,
                c.name,
                c.icon,
                (c.user is null),
                c.isActive
            )
            from Category c
            where c.user.id = :userId or c.user is null
            order by c.name asc
            """)
    List<CategoryRes> findByUserIncludingDisabled(@Param("userId") Long userId);

    // Find by user + name regardless of active status (reactivate-or-update case)
    Optional<Category> findByUserIdAndNameIgnoreCase(Long userId, String name);

    Optional<Category> findByIdAndUserId(Long categoryId, Long userId);
}
