package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.CategoryDTO;
import au.edu.sydney.uni.trackerbackend.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "http://localhost:5173")
//FOR now, since login and user are not implemented yet, I'll omit {userId} from the url above
public class CategoryController {
    private final CategoryService categoryService;

    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories(@RequestParam(required = false) Long userId){
        List<CategoryDTO> categories = categoryService.getCategories(userId);
        return ResponseEntity.ok(categories);
    }

    @PostMapping
    public ResponseEntity<CategoryDTO> createCategory(@RequestParam(required = false) Long userId, @RequestBody CreateCategoryRequest request){
        CategoryDTO category = categoryService.createCategory(userId, request.name, request.icon);
        return ResponseEntity.ok(category);
    }

    @DeleteMapping("/id")
    public void deleteCategory(@RequestParam(required = false) Long userId, @RequestParam Long id){
        categoryService.deleteCategory(userId, id);
    }

    public static class CreateCategoryRequest{
        public String name;
        public String icon;
    }
}
