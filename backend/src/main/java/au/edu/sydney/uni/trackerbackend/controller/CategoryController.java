package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.CategoryRes;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService service;
    private final CategoryRepository repo;

    public record CategoryCreateReq(
            @NotBlank @Size(max = 80) String name,

            @Size(max = 32) String icon) {
    }

    /**
     * Get category list, including the user custom categories and global preset
     * ones.
     * If includedDisabled - include the disabled categories - to be displayed in
     * Transaction List in Dashboard page (Transaction History)
     */
    @GetMapping
    public ResponseEntity<List<CategoryRes>> getAllCategories(
            @AuthenticationPrincipal(expression = "id") long userId,
            @RequestParam(defaultValue = "false") boolean includeDisabled) {
        List<CategoryRes> categories;
        if (includeDisabled) {
            categories = repo.findByUserIncludingDisabled(userId);
        } else {
            categories = repo.findVisibleActiveCategoryViews(userId);
        }

        return ResponseEntity.ok(categories);
    }

    /**
     * Create or reactivate a category (upsert-by-name for this user).
     * - Input: name, icon
     * - Behavior: if (userId, name) exists, reactivate + update; else create active
     * - Returns: 201 + resource body (CategoryRes)
     */
    @Operation(summary = "Create or reactivate a category", description = "Upserts by (userId, name). If it exists (even inactive), reactivates and updates attributes.")
    @ApiResponse(responseCode = "201", description = "Created")
    @PostMapping
    public ResponseEntity<CategoryRes> createCategory(
            @AuthenticationPrincipal(expression = "id") Long userId,
            @RequestBody CategoryCreateReq req) {
        CategoryRes res = service.createOrReactivate(userId, req.name(), req.icon());
        var location = "/api/categories/" + res.id();
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header(HttpHeaders.LOCATION, location)
                .body(res);
    }

    /**
     * Toggle a category's active status.
     * - No request body
     * - Returns: 204 No Content (idempotent; preset/ownership guarded in service)
     */
    @Operation(summary = "Deactivate a category (soft delete)")
    @ApiResponse(responseCode = "204", description = "No Content")
    @PutMapping("/toggle/{id}")
    public ResponseEntity<Void> toggleActiveStatus(
            @AuthenticationPrincipal(expression = "id") Long userId,
            @PathVariable Long id,
            @RequestBody boolean activate) {
        service.toggleActiveStatus(userId, id, activate);
        return ResponseEntity.noContent().build();
    }

    /**
     * Update a category.
     * - Input: name, icon
     * - Returns: 201 + resource body (CategoryRes)
     */
    @Operation(summary = "Update a category")
    @ApiResponse(responseCode = "200", description = "Updated")
    @PutMapping("/{id}")
    public ResponseEntity<CategoryRes> updateCategory(
            @AuthenticationPrincipal(expression = "id") Long userId,
            @PathVariable Long id,
            @RequestBody CategoryCreateReq req) {
        CategoryRes updated = service.update(userId, id, req.name(), req.icon());
        var location = "/api/categories/" + updated.id();
        return ResponseEntity
                .status(HttpStatus.OK)
                .header(HttpHeaders.LOCATION, location)
                .body(updated);
    }

    /**
     * Check if the category is currently in any budget
     */
    @GetMapping("/{id}/check-used")
    public ResponseEntity<Map<String, Boolean>> checkCategoryInUse(
            @AuthenticationPrincipal(expression = "id") long userId,
            @PathVariable Long id) {
        boolean inUse = service.isCategoryUsedInCurrentMonthBudget(id);
        return ResponseEntity.ok(Collections.singletonMap("inUse", inUse));
    }
}
