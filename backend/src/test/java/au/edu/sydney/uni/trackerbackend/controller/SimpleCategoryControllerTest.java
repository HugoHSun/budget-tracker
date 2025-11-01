package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SimpleCategoryControllerTest {

    @Mock
    private CategoryService categoryService;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryController categoryController;

    @Test
    void testGetAllCategories() {
        long userId = 7L;
        List<CategoryRes> categories = List.of(
            new CategoryRes(1L, "Food", "🍔", true, true),
            new CategoryRes(2L, "Transport", "🚗", false, true)
        );
        when(categoryRepository.findVisibleActiveCategoryViews(userId)).thenReturn(categories);

        ResponseEntity<List<CategoryRes>> response =
            categoryController.getAllCategories(userId, false);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(categories, response.getBody());
        verify(categoryRepository).findVisibleActiveCategoryViews(userId);
    }

    @Test
    void testGetAllCategoriesEmptyList() {
        long userId = 42L;
        when(categoryRepository.findVisibleActiveCategoryViews(userId)).thenReturn(Collections.emptyList());

        ResponseEntity<List<CategoryRes>> response =
            categoryController.getAllCategories(userId, false);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Collections.emptyList(), response.getBody());
        verify(categoryRepository).findVisibleActiveCategoryViews(userId);
    }
}
