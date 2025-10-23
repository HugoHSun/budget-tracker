package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.config.TestSecurityConfig;
import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.service.CategoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CategoryController.class)
@Import(TestSecurityConfig.class)
class CategoryControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private CategoryService categoryService;

        @MockitoBean
        private CategoryRepository categoryRepository;

        @Test
        @WithMockUser
        void testGetAllCategories() throws Exception {
                // Given
                List<CategoryRes> categories = Arrays.asList(
                                new CategoryRes(1L, "Food", "🍕", false, true),
                                new CategoryRes(2L, "Transportation", "🚗", true, true));
                when(categoryRepository.findVisibleActiveCategoryViews(anyLong())).thenReturn(categories);

                // when and then
                mockMvc.perform(get("/api/categories")
                                .with(user("testuser")))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(2))
                                .andExpect(jsonPath("$[0].id").value(1))
                                .andExpect(jsonPath("$[0].name").value("Food"))
                                .andExpect(jsonPath("$[1].id").value(2))
                                .andExpect(jsonPath("$[1].name").value("Transportation"));
        }

        @Test
        @WithMockUser
        void testCreateCategory() throws Exception {
                // Given
                CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("Entertainment",
                                "🎬");
                CategoryRes response = new CategoryRes(3L, "Entertainment", "🎬", false, true);

                when(categoryService.createOrReactivate(anyLong(), eq("Entertainment"), eq("🎬")))
                                .thenReturn(response);

                // when and then
                mockMvc.perform(post("/api/categories")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andExpect(header().string("Location", "/api/categories/3"))
                                .andExpect(jsonPath("$.id").value(3))
                                .andExpect(jsonPath("$.name").value("Entertainment"))
                                .andExpect(jsonPath("$.icon").value("🎬"));
        }

        @Test
        @WithMockUser
        void testCreateCategoryWithInvalidData() throws Exception {
                // Given - empty name (invalid)
                CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("", "🎬");

                // when and then
                mockMvc.perform(post("/api/categories")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser
        void testCreateCategoryWithNullIcon() throws Exception {
                // Given
                CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("Health", null);
                CategoryRes response = new CategoryRes(4L, "Health", null, false, true);

                when(categoryService.createOrReactivate(anyLong(), eq("Health"), isNull()))
                                .thenReturn(response);

                // when and then
                mockMvc.perform(post("/api/categories")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.name").value("Health"))
                                .andExpect(jsonPath("$.icon").isEmpty());
        }

        @Test
        @WithMockUser
        void testDeactivateCategory() throws Exception {
                // Given
                Long categoryId = 1L;
                doNothing().when(categoryService).toggleActiveStatus(anyLong(), eq(categoryId), eq(false));

                // when and then
                mockMvc.perform(put("/api/categories/toggle/{id}", categoryId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("false")
                                .with(csrf())
                                .with(user("testuser")))
                                .andExpect(status().isNoContent());

                verify(categoryService).toggleActiveStatus(anyLong(), eq(categoryId), eq(false));
        }

        @Test
        void testGetAllCategoriesUnauthorized() throws Exception {
                // when and then
                mockMvc.perform(get("/api/categories"))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void testCreateCategoryUnauthorized() throws Exception {
                // Given
                CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("Test", "🔬");

                // when and then
                mockMvc.perform(post("/api/categories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void testDeactivateCategoryUnauthorized() throws Exception {
                // when and then
                mockMvc.perform(delete("/api/categories/1"))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        @WithMockUser
        void testCreateCategoryValidationError() throws Exception {
                // Given - invalid request with blank name
                CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("", "🔬");

                // when and then
                mockMvc.perform(post("/api/categories")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(categoryService, never()).createOrReactivate(anyLong(), anyString(), anyString());
        }

        @Test
        @WithMockUser
        void testCreateCategoryWithLongIcon() throws Exception {
                // Given - icon that exceeds max length
                String longIcon = "🔬".repeat(50); // Exceeds 32 char limit
                CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("Science",
                                longIcon);

                // when and then
                mockMvc.perform(post("/api/categories")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(categoryService, never()).createOrReactivate(anyLong(), anyString(), anyString());
        }

        @Test
        @WithMockUser
        void testCreateCategoryWithLongName() throws Exception {
                // Given - name that exceeds max length
                String longName = "A".repeat(85); // exceeds 80 char limit
                CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq(longName, "🔬");

                // when and then
                mockMvc.perform(post("/api/categories")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());

                verify(categoryService, never()).createOrReactivate(anyLong(), anyString(), anyString());
        }

        @Test
        @WithMockUser
        void testGetAllCategoriesEmptyList() throws Exception {
                // Given
                when(categoryRepository.findVisibleActiveCategoryViews(anyLong())).thenReturn(List.of());

                // when and then
                mockMvc.perform(get("/api/categories")
                                .with(user("testuser")))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$").isEmpty());

                verify(categoryRepository).findVisibleActiveCategoryViews(anyLong());
        }

        @Test
        @WithMockUser
        void testCreateCategoryServiceException() throws Exception {
                // Given
                CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("Food", "🍕");
                when(categoryService.createOrReactivate(anyLong(), eq("Food"), eq("🍕")))
                                .thenThrow(new RuntimeException("Service error"));

                // when and then
                mockMvc.perform(post("/api/categories")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isInternalServerError());

                verify(categoryService).createOrReactivate(anyLong(), eq("Food"), eq("🍕"));
        }

        @Test
        @WithMockUser
        void testDeactivateCategoryServiceException() throws Exception {
                // Given
                Long categoryId = 1L;
                doThrow(new RuntimeException("Service error"))
                                .when(categoryService).toggleActiveStatus(anyLong(), eq(categoryId), eq(false));

                // when and then
                mockMvc.perform(put("/api/categories/toggle/{id}", categoryId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("false")
                                .with(csrf())
                                .with(user("testuser")))
                                .andExpect(status().isInternalServerError());

                verify(categoryService).toggleActiveStatus(anyLong(), eq(categoryId), eq(false));
        }

        @Test
        @WithMockUser
        void testCreateCategoryMalformedJson() throws Exception {
                // when and then
                mockMvc.perform(post("/api/categories")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{invalid json"))
                                .andExpect(status().isBadRequest());

                verify(categoryService, never()).createOrReactivate(anyLong(), anyString(), anyString());
        }

        @Test
        @WithMockUser
        void testCreateCategoryWithEmptyStringIcon() throws Exception {
                // Given
                CategoryController.CategoryCreateReq request = new CategoryController.CategoryCreateReq("Transport",
                                "");
                CategoryRes response = new CategoryRes(5L, "Transport", "", false, true);

                when(categoryService.createOrReactivate(anyLong(), eq("Transport"), eq("")))
                                .thenReturn(response);

                // when and then
                mockMvc.perform(post("/api/categories")
                                .with(csrf())
                                .with(user("testuser"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andExpect(header().string("Location", "/api/categories/5"))
                                .andExpect(jsonPath("$.id").value(5))
                                .andExpect(jsonPath("$.name").value("Transport"))
                                .andExpect(jsonPath("$.icon").value(""));

                verify(categoryService).createOrReactivate(anyLong(), eq("Transport"), eq(""));
        }

        @Test
        @WithMockUser
        void testDeactivateCategoryWithInvalidId() throws Exception {
                // Given
                String invalidId = "invalid";

                // when and then
                mockMvc.perform(put("/api/categories/toggle/{id}", invalidId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("false")
                                .with(csrf())
                                .with(user("testuser")))
                                .andExpect(status().isBadRequest());

                verify(categoryService, never()).toggleActiveStatus(anyLong(), anyLong(), anyBoolean());
        }

}