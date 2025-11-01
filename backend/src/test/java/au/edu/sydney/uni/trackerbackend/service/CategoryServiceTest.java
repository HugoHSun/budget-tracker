package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.repository.MonthlyBudgetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MonthlyBudgetRepository monthlyBudgetRepository;

    @InjectMocks
    private CategoryService categoryService;

    private User testUser;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        testUser = new User("test@example.com", "John", "Doe", "USD", "hashedPassword");
        testCategory = new Category(testUser, "Food", "🍕", true);
    }

    @Test
    void testCreateOrReactivateNewCategory() {
        // Given
        Long userId = 1L;
        String name = "Transportation";
        String icon = "🚗";

        when(categoryRepository.findByUserIdAndNameIgnoreCase(userId, name.trim()))
                .thenReturn(Optional.empty());
        when(userRepository.getReferenceById(userId)).thenReturn(testUser);
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        // When
        CategoryRes result = categoryService.createOrReactivate(userId, name, icon);

        // Then
        assertNotNull(result);
        assertEquals(testCategory.getName(), result.name());
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void testCreateOrReactivateExistingInactiveCategory() {
        // Given
        Long userId = 1L;
        String name = "Food";
        String icon = "🍕";
        Category inactiveCategory = new Category(testUser, "Food", "🍔", false);

        when(categoryRepository.findByUserIdAndNameIgnoreCase(userId, name.trim()))
                .thenReturn(Optional.of(inactiveCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(inactiveCategory);

        // When
        CategoryRes result = categoryService.createOrReactivate(userId, name, icon);

        // Then
        assertNotNull(result);
        assertTrue(inactiveCategory.isActive());
        assertEquals(icon, inactiveCategory.getIcon());
        verify(categoryRepository).save(inactiveCategory);
    }

    @Test
    void testCreateOrReactivateWithDataIntegrityViolation() {
        // Given
        Long userId = 1L;
        String name = "Food";
        String icon = "🍕";
        Category conflictCategory = new Category(testUser, "Food", "🍔", false);

        when(categoryRepository.findByUserIdAndNameIgnoreCase(userId, name.trim()))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(conflictCategory));
        when(userRepository.getReferenceById(userId)).thenReturn(testUser);
        when(categoryRepository.save(any(Category.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate key"))
                .thenReturn(conflictCategory);

        // When
        CategoryRes result = categoryService.createOrReactivate(userId, name, icon);

        // Then
        assertNotNull(result);
        assertTrue(conflictCategory.isActive());
        assertEquals(icon, conflictCategory.getIcon());
        verify(categoryRepository, times(2)).save(any(Category.class));
    }

    @Test
    void testCreateOrReactivateWithWhitespace() {
        // Given
        Long userId = 1L;
        String name = "  Food  ";
        String icon = " 🍕 ";

        when(categoryRepository.findByUserIdAndNameIgnoreCase(userId, name.trim()))
                .thenReturn(Optional.empty());
        when(userRepository.getReferenceById(userId)).thenReturn(testUser);
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        // When
        CategoryRes result = categoryService.createOrReactivate(userId, name, icon);

        // Then
        assertNotNull(result);
        verify(categoryRepository)
                .save(argThat(category -> "Food".equals(category.getName()) && "🍕".equals(category.getIcon())));
    }

    @Test
    void testCreateOrReactivateWithNullIcon() {
        // Given
        Long userId = 1L;
        String name = "Food";
        String icon = null;

        when(categoryRepository.findByUserIdAndNameIgnoreCase(userId, name.trim()))
                .thenReturn(Optional.empty());
        when(userRepository.getReferenceById(userId)).thenReturn(testUser);
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        // When
        CategoryRes result = categoryService.createOrReactivate(userId, name, icon);

        // Then
        assertNotNull(result);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void testDeactivateUserOwnedCategory() {
        // Given
        Long userId = 1L;
        Long categoryId = 1L;
        // Mock a user with the matching ID
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(userId);
        testCategory.setUser(mockUser);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(testCategory)).thenReturn(testCategory);

        // When
        categoryService.toggleActiveStatus(userId, categoryId, false);

        // Then
        assertFalse(testCategory.isActive());
        verify(categoryRepository).save(testCategory);
    }

    @Test
    void testDeactivateAlreadyInactiveCategory() {
        // Given
        Long categoryId = 1L;
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(1L);
        testCategory.setUser(mockUser);
        testCategory.setActive(false); // Already inactive

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));

        // When
        categoryService.toggleActiveStatus(1L, categoryId, false);

        // Then
        verify(categoryRepository, never()).save(any()); // Ensure save is not called
    }

    @Test
    void testDeactivateCategoryNotFound() {
        // Given
        Long userId = 1L;
        Long categoryId = 999L;

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        // when and then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> categoryService.toggleActiveStatus(userId, categoryId, false));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void testDeactivatePresetCategory() {
        // Given
        Long userId = 1L;
        Long categoryId = 1L;
        Category presetCategory = new Category(null, "Preset", "⭐", true);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(presetCategory));

        // when and then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> categoryService.toggleActiveStatus(userId, categoryId, false));
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void testDeactivateNotOwnedCategory() {
        // Given
        Long userId = 1L;
        Long categoryId = 1L;
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(2L); // Different user ID
        testCategory.setUser(mockUser);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));

        // when and then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> categoryService.toggleActiveStatus(userId, categoryId, false));
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    // Additional tests for improved coverage

    @Test
    void testActivateUserOwnedCategory() {
        Long userId = 1L;
        Long categoryId = 1L;
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(userId);
        testCategory.setUser(mockUser);
        testCategory.setActive(false);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(testCategory)).thenReturn(testCategory);

        categoryService.toggleActiveStatus(userId, categoryId, true);

        assertTrue(testCategory.isActive());
        verify(categoryRepository).save(testCategory);
    }

    @Test
    void testUpdateCategorySuccess() {
        Long userId = 1L;
        Long categoryId = 1L;
        String newName = "Updated Food";
        String newIcon = "🥗";
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(userId);
        testCategory.setUser(mockUser);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(testCategory)).thenReturn(testCategory);

        CategoryRes result = categoryService.update(userId, categoryId, newName, newIcon);

        assertNotNull(result);
        assertEquals(newName, testCategory.getName());
        assertEquals(newIcon, testCategory.getIcon());
        verify(categoryRepository).save(testCategory);
    }

    @Test
    void testUpdateCategoryWithWhitespace() {
        Long userId = 1L;
        Long categoryId = 1L;
        String newName = "  Updated Name  ";
        String newIcon = "  🥗  ";
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(userId);
        testCategory.setUser(mockUser);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(testCategory)).thenReturn(testCategory);

        CategoryRes result = categoryService.update(userId, categoryId, newName, newIcon);

        assertNotNull(result);
        assertEquals("Updated Name", testCategory.getName());
        assertEquals("🥗", testCategory.getIcon());
        verify(categoryRepository).save(testCategory);
    }

    @Test
    void testUpdateCategoryWithNullIcon() {
        Long userId = 1L;
        Long categoryId = 1L;
        String newName = "Updated Name";
        String newIcon = null;
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(userId);
        testCategory.setUser(mockUser);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(testCategory)).thenReturn(testCategory);

        CategoryRes result = categoryService.update(userId, categoryId, newName, newIcon);

        assertNotNull(result);
        assertEquals(newName, testCategory.getName());
        assertNull(testCategory.getIcon());
        verify(categoryRepository).save(testCategory);
    }

    @Test
    void testUpdateCategoryNotFound() {
        Long userId = 1L;
        Long categoryId = 999L;

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> categoryService.update(userId, categoryId, "Name", "Icon"));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void testUpdatePresetCategory() {
        Long userId = 1L;
        Long categoryId = 1L;
        Category presetCategory = new Category(null, "Preset", "⭐", true);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(presetCategory));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> categoryService.update(userId, categoryId, "Name", "Icon"));
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void testUpdateNotOwnedCategory() {
        Long userId = 1L;
        Long categoryId = 1L;
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(2L);
        testCategory.setUser(mockUser);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> categoryService.update(userId, categoryId, "Name", "Icon"));
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void testToggleActiveStatusSuccess() {
        // Given
        Long categoryId = 1L;
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(1L);
        testCategory.setUser(mockUser);
        testCategory.setActive(false);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));

        // When
        categoryService.toggleActiveStatus(1L, categoryId, true);

        // Then
        verify(categoryRepository).save(testCategory);
        assertTrue(testCategory.isActive());
    }

    @Test
    void testToggleActiveStatusCategoryNotFound() {
        // Given
        Long userId = 1L;
        Long categoryId = 2L;
        boolean newStatus = false;

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        // When
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> categoryService.toggleActiveStatus(userId, categoryId, newStatus));

        // Then
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void testIsCategoryUsedInCurrentMonthBudgetTrue() {
        // Given
        Long userId = 1L;
        Long categoryId = 1L;
        YearMonth currentMonth = YearMonth.now();

        when(monthlyBudgetRepository.findByUserIdAndYearMonthAndCategoryId(userId, currentMonth, categoryId))
                .thenReturn(Optional.of(new au.edu.sydney.uni.trackerbackend.model.MonthlyBudget()));

        // when
        boolean result = categoryService.isCategoryUsedInCurrentMonthBudget(userId, categoryId);

        // then
        assertTrue(result);
        verify(monthlyBudgetRepository).findByUserIdAndYearMonthAndCategoryId(userId, currentMonth, categoryId);
    }

    @Test
    void testIsCategoryUsedInCurrentMonthBudgetFalse() {
        // Given
        Long userId = 1L;
        Long categoryId = 1L;
        YearMonth currentMonth = YearMonth.now();

        when(monthlyBudgetRepository.findByUserIdAndYearMonthAndCategoryId(userId, currentMonth, categoryId))
                .thenReturn(Optional.empty());

        // When
        boolean result = categoryService.isCategoryUsedInCurrentMonthBudget(userId, categoryId);

        // Then
        assertFalse(result);
        verify(monthlyBudgetRepository).findByUserIdAndYearMonthAndCategoryId(userId, currentMonth, categoryId);
    }
}