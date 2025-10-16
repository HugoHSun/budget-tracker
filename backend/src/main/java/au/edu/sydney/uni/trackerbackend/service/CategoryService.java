package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@Service
public class CategoryService {

    private final CategoryRepository repo;
    private final UserRepository userRepo;

    @Transactional
    public CategoryRes createOrReactivate(Long userId, String name, String icon) {
        String cleanName = name.trim();
        String cleanIcon = icon == null ? null : icon.trim();

        var existingCategory = repo.findByUserIdAndNameIgnoreCase(userId, cleanName);
        // Reactivate when userId and name matches an inactive category
        if (existingCategory.isPresent()) {
            Category category = existingCategory.get();

            category.setActive(true);
            category.setName(cleanName);
            category.setIcon(cleanIcon);

            category = repo.save(category);
            return toRes(category);
        }

        // Create new category when no match
        var user = userRepo.getReferenceById(userId);
        var category = new Category(user, cleanName, cleanIcon, true);
        try {
            category = repo.save(category);
            return toRes(category);
        } catch (DataIntegrityViolationException ex) {
            // Race: another request inserted the same (user_id, name)
            // Retry by fetching and reactivating/updating
            var conflict = repo.findByUserIdAndNameIgnoreCase(userId, cleanName)
                .orElseThrow(() -> ex);
            if (!conflict.isActive()) conflict.setActive(true);
            conflict.setIcon(cleanIcon);
            var saved = repo.save(conflict);
            return toRes(saved);
        }
    }

    @Transactional
    public void deactivate(Long userId, Long categoryId) {
        var cat = repo.findById(categoryId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));

        if (cat.getUser() == null)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Preset categories cannot be modified");
        if (!cat.getUser().getId().equals(userId))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this category");

        if (cat.isActive()) {
            cat.setActive(false);
            repo.save(cat);
        }

        
        // Idempotent: already inactive → do nothing
    }

    @Transactional
    public CategoryRes update(Long userId, Long categoryId, String name, String icon) {
        var cat = repo.findById(categoryId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));

        if (cat.getUser() == null)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Preset categories cannot be modified");
        if (!cat.getUser().getId().equals(userId))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this category");

        String cleanName = name.trim();
        String cleanIcon = icon == null ? null : icon.trim();
        
        cat.setName(cleanName);
        cat.setIcon(cleanIcon);
        var res = repo.save(cat);

        return toRes(res);
        
    }

    private CategoryRes toRes(Category c) {
        return new CategoryRes(
            c.getId(),
            c.getName(),
            c.getIcon(),
            c.getUser() == null,
            c.isActive()
        );
    }
}
