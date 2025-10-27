package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SimpleCategoryControllerUnitTest {

    @Mock
    private CategoryService categoryService;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryController categoryController;

    @BeforeEach
    void setUp() {
        // Setup is handled by @Mock and @InjectMocks annotations
    }

    @Test
    void testGetAllCategoriesSuccess() {
        // Given
        long userId = 123L;
        List<CategoryRes> mockCategories = Arrays.asList(
                new CategoryRes(1L, "Food", "🍔", false, true),
                new CategoryRes(2L, "Transport", "🚗", true, true));
        when(categoryRepository.findVisibleActiveCategoryViews(userId)).thenReturn(mockCategories);

        // When
        ResponseEntity<List<CategoryRes>> response = categoryController.getAllCategories(userId, false);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockCategories, response.getBody());
        assertEquals(2, response.getBody().size());
        verify(categoryRepository).findVisibleActiveCategoryViews(userId);
    }

    @Test
    void testGetAllCategoriesEmptyList() {
        // Given
        long userId = 456L;
        List<CategoryRes> emptyCategories = Collections.emptyList();
        when(categoryRepository.findVisibleActiveCategoryViews(userId)).thenReturn(emptyCategories);

        // When
        ResponseEntity<List<CategoryRes>> response = categoryController.getAllCategories(userId, false);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(emptyCategories, response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(categoryRepository).findVisibleActiveCategoryViews(userId);
    }

    @Test
    void testCreateCategorySuccess() {
        // Given
        Long userId = 789L;
        CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("Groceries", "🛒");

        CategoryRes mockCategory = new CategoryRes(1L, "Groceries", "🛒", false, true);
        when(categoryService.createOrReactivate(userId, request.name(), request.icon()))
                .thenReturn(mockCategory);

        // When
        ResponseEntity<CategoryRes> response = categoryController.createCategory(userId, request);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(mockCategory, response.getBody());
        assertEquals("/api/categories/1", response.getHeaders().getFirst("Location"));
        verify(categoryService).createOrReactivate(userId, request.name(), request.icon());
    }

    @Test
    void testDeactivateCategorySuccess() {
        // Given
        Long userId = 123L;
        Long categoryId = 456L;

        // When
        ResponseEntity<Void> response = categoryController.toggleActiveStatus(userId, categoryId, false);

        // Then
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(categoryService).toggleActiveStatus(userId, categoryId, false);
    }

    @Test
    void testCategoryCreateReqRecord() {
        // Given
        String name = "Entertainment";
        String icon = "🎬";

        // When
        CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq(name, icon);

        // Then
        assertEquals(name, request.name());
        assertEquals(icon, request.icon());
    }

    @Test
    void testCategoryResRecord() {
        // Given
        Long id = 1L;
        String name = "Health";
        String icon = "🏥";
        boolean preset = true;

        // When
        CategoryRes categoryRes = new CategoryRes(id, name, icon, preset, true);

        // Then
        assertEquals(id, categoryRes.id());
        assertEquals(name, categoryRes.name());
        assertEquals(icon, categoryRes.icon());
        assertEquals(preset, categoryRes.preset());
    }

    @Test
    void testCategoryControllerConstructor() {
        // Given
        CategoryService service = mock(CategoryService.class);
        CategoryRepository repository = mock(CategoryRepository.class);

        // When
        CategoryController controller = new CategoryController(service, repository);

        // Then
        assertNotNull(controller);
    }

    @Test
    void testGetCategoriesWithDifferentUserIds() {
        // Test individual user IDs separately
        long userId1 = 1L;
        List<CategoryRes> mockCategories1 = Arrays.asList(
                new CategoryRes(1L, "Food " + userId1, "🍔", false, true));
        when(categoryRepository.findVisibleActiveCategoryViews(userId1)).thenReturn(mockCategories1);

        ResponseEntity<List<CategoryRes>> response1 = categoryController.getAllCategories(userId1, false);
        assertEquals(HttpStatus.OK, response1.getStatusCode());
        assertEquals(1, response1.getBody().size());
        assertTrue(response1.getBody().get(0).name().contains(String.valueOf(userId1)));
    }

    @Test
    void testCreateCategoryWithDifferentIcons() {
        // Test individual icons separately
        Long userId = 555L;
        String icon = "🎵";

        CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("Music", icon);

        CategoryRes mockCategory = new CategoryRes(1L, "Music", icon, false, true);
        when(categoryService.createOrReactivate(userId, request.name(), request.icon()))
                .thenReturn(mockCategory);

        ResponseEntity<CategoryRes> response = categoryController.createCategory(userId, request);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(icon, response.getBody().icon());
    }

    @Test
    void testDeactivateCategoryWithDifferentIds() {
        // Test individual IDs separately
        Long userId = 888L;
        Long categoryId = 999L;

        ResponseEntity<Void> response = categoryController.toggleActiveStatus(userId, categoryId, false);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(categoryService).toggleActiveStatus(userId, categoryId, false);
    }

    @Test
    void testCategoryCreateReqWithEmptyIcon() {
        // Given
        CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("No Icon", "");

        // when or then
        assertEquals("No Icon", request.name());
        assertEquals("", request.icon());
    }

    @Test
    void testCategoryCreateReqWithNullIcon() {
        // Given
        CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("Null Icon", null);

        // when or then
        assertEquals("Null Icon", request.name());
        assertNull(request.icon());
    }

    @Test
    void testCreateCategoryWithLongName() {
        // Given
        Long userId = 123L;
        String longName = "A".repeat(50);
        CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq(longName, "📝");

        CategoryRes mockCategory = new CategoryRes(1L, longName, "📝", false, true);
        when(categoryService.createOrReactivate(userId, request.name(), request.icon()))
                .thenReturn(mockCategory);

        // When
        ResponseEntity<CategoryRes> response = categoryController.createCategory(userId, request);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(longName, response.getBody().name());
        assertEquals(50, response.getBody().name().length());
    }

    @Test
    void testCreateCategoryWithSpecialCharacters() {
        // Given
        Long userId = 456L;
        String specialName = "Special & Chars! @#$%";
        CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq(specialName, "⭐");

        CategoryRes mockCategory = new CategoryRes(1L, specialName, "⭐", false, true);
        when(categoryService.createOrReactivate(userId, request.name(), request.icon()))
                .thenReturn(mockCategory);

        // When
        ResponseEntity<CategoryRes> response = categoryController.createCategory(userId, request);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(specialName, response.getBody().name());
    }

    @Test
    void testCategoryResWithDifferentData() {
        // Test various category data combinations
        Object[][] categoryData = {
                { 1L, "Food", "🍔", false },
                { 999L, "Very Long Category Name Here", "🏠", true },
                { 0L, "Zero", null, false },
                { Long.MAX_VALUE, "", "🌟", true }
        };

        for (Object[] data : categoryData) {
            // When
            CategoryRes categoryRes = new CategoryRes((Long) data[0], (String) data[1], (String) data[2],
                    (Boolean) data[3], true);

            // Then
            assertEquals(data[0], categoryRes.id());
            assertEquals(data[1], categoryRes.name());
            assertEquals(data[2], categoryRes.icon());
            assertEquals(data[3], categoryRes.preset());
        }
    }

    @Test
    void testCategoryCreateReqFieldAccess() {
        // Given
        CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("Test", "🧪");

        // when or then - test that we can access all fields
        assertNotNull(request.name());
        assertNotNull(request.icon());
        assertEquals("Test", request.name());
        assertEquals("🧪", request.icon());
    }

    @Test
    void testCategoryResPresetField() {
        // Test preset field specifically
        CategoryRes presetCategory = new CategoryRes(1L, "Preset Category", "📋", true, true);
        CategoryRes userCategory = new CategoryRes(2L, "User Category", "👤", false, true);

        assertTrue(presetCategory.preset());
        assertFalse(userCategory.preset());
    }

    @Test
    void testCategoryCreateReqValidation() {
        // Test that we can create requests with various name lengths
        CategoryController.CategoryCreateReq shortName = new CategoryController.CategoryCreateReq("A", "📌");
        CategoryController.CategoryCreateReq maxName = new CategoryController.CategoryCreateReq("A".repeat(80), "📏");

        assertEquals(1, shortName.name().length());
        assertEquals(80, maxName.name().length());
    }
}