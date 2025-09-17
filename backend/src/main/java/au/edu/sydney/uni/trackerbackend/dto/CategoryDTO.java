package au.edu.sydney.uni.trackerbackend.dto;

import au.edu.sydney.uni.trackerbackend.model.Category;
import lombok.Getter;

@Getter
public class CategoryDTO {
    private Long id;
    private Long userId;
    private String name;
    private String icon;
    private boolean is_active;

    public CategoryDTO(Category category) {
        this.id = category.getId();
        this.userId = category.getUser() != null ? category.getUser().getId() : null;
        this.name = category.getName();
        this.icon = category.getIcon();
        this.is_active = category.isActive();
    }
}
