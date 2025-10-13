package au.edu.sydney.uni.trackerbackend.repository;

import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@TestPropertySource(locations = "classpath:application-test.properties")
class CategoryRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CategoryRepository categoryRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("test@example.com", "John", "Doe", "USD", "hashedPassword");
        testUser = entityManager.persistAndFlush(testUser);
    }

    @Test
    void testFindVisibleActiveCategoryViews() {
        // Given
        Category userCategory = new Category(testUser, "Food", "🍕", true);
        Category presetCategory = new Category(null, "Transportation", "🚗", true);
        Category inactiveCategory = new Category(testUser, "Inactive", "❌", false);

        entityManager.persistAndFlush(userCategory);
        entityManager.persistAndFlush(presetCategory);
        entityManager.persistAndFlush(inactiveCategory);

        // When
        List<CategoryRes> categories = categoryRepository.findVisibleActiveCategoryViews(testUser.getId());

        // Then
        assertEquals(2, categories.size());

        // Check user category
        CategoryRes userCategoryRes = categories.stream()
                .filter(c -> "Food".equals(c.name()))
                .findFirst()
                .orElse(null);
        assertNotNull(userCategoryRes);
        assertFalse(userCategoryRes.preset());
        assertEquals("🍕", userCategoryRes.icon());

        // Check preset category
        CategoryRes presetCategoryRes = categories.stream()
                .filter(c -> "Transportation".equals(c.name()))
                .findFirst()
                .orElse(null);
        assertNotNull(presetCategoryRes);
        assertTrue(presetCategoryRes.preset());
        assertEquals("🚗", presetCategoryRes.icon());
    }

    @Test
    void testFindByUserIdAndNameIgnoreCase() {
        // Given
        Category category = new Category(testUser, "FOOD", "🍕", true);
        entityManager.persistAndFlush(category);

        // When
        Optional<Category> found = categoryRepository.findByUserIdAndNameIgnoreCase(testUser.getId(), "food");

        // Then
        assertTrue(found.isPresent());
        assertEquals("FOOD", found.get().getName());
        assertEquals(testUser.getId(), found.get().getUser().getId());
    }

    @Test
    void testFindByUserIdAndNameIgnoreCaseNotFound() {
        // When
        Optional<Category> found = categoryRepository.findByUserIdAndNameIgnoreCase(testUser.getId(), "nonexistent");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    void testFindByUserIdAndNameIgnoreCaseInactiveCategory() {
        // Given
        Category inactiveCategory = new Category(testUser, "Inactive", "❌", false);
        entityManager.persistAndFlush(inactiveCategory);

        // When
        Optional<Category> found = categoryRepository.findByUserIdAndNameIgnoreCase(testUser.getId(), "inactive");

        // Then
        assertTrue(found.isPresent());
        assertFalse(found.get().isActive());
    }

    @Test
    void testSaveCategory() {
        // Given
        Category category = new Category(testUser, "Entertainment", "🎬", true);

        // When
        Category saved = categoryRepository.save(category);

        // Then
        assertNotNull(saved.getId());
        assertEquals("Entertainment", saved.getName());
        assertEquals("🎬", saved.getIcon());
        assertTrue(saved.isActive());
        assertEquals(testUser.getId(), saved.getUser().getId());
    }

    @Test
    void testDeleteCategory() {
        // Given
        Category category = new Category(testUser, "ToDelete", "🗑️", true);
        category = entityManager.persistAndFlush(category);
        Long categoryId = category.getId();

        // When
        categoryRepository.delete(category);
        entityManager.flush();

        // Then
        Optional<Category> found = categoryRepository.findById(categoryId);
        assertFalse(found.isPresent());
    }
}