package au.edu.sydney.uni.trackerbackend.service;

import au.edu.sydney.uni.trackerbackend.dto.CategoryDTO;
import au.edu.sydney.uni.trackerbackend.model.Category;
import au.edu.sydney.uni.trackerbackend.repository.CategoryRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Stream;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<CategoryDTO> getCategories(Long userId) {
        List<Category> globalCategories =  categoryRepository.findByUser(null);
        if (userId == null) {
            return globalCategories.stream().map(CategoryDTO::new).toList();
        }
        List<Category> userCategories = categoryRepository.findByUser(userRepository.getReferenceById(userId));

        //Merge them and get DTO
        return Stream.concat(globalCategories.stream(), userCategories.stream())
            .map(CategoryDTO::new).toList();
    }

    @Transactional
    public CategoryDTO createCategory(Long userId, String name, String icon) {
        Category category;
        if (userId == null) { //global categories
            category = new Category(null, name, icon, true);
        } else {
            category = new Category(userRepository.getReferenceById(userId), name, icon, true);
        }
        category = categoryRepository.save(category);
        return new CategoryDTO(category);
    }

    @Transactional
    public void deleteCategory(Long userId, Long id){
        if (userId == null) {
            //can't remove? cuz is global?
            return;
        }
        categoryRepository.deleteByIdAndUser(categoryRepository.getReferenceById(id), userRepository.getReferenceById(userId));
    }
}
