package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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
        Long userId = 1L;
        Long categoryId = 1L;
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(userId);
        testCategory.setUser(mockUser);
        testCategory.setActive(false);

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));

        // When
        categoryService.toggleActiveStatus(userId, categoryId, false);

        // Then
        verify(categoryRepository, never()).save(any());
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
}