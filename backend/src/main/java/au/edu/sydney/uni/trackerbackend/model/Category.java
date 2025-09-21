package au.edu.sydney.uni.trackerbackend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Category extends BaseModel {
    /** NULL user => preset (global) category;
    non-null => user-own category */
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(length = 32)
    private String icon;

    // Soft delete / hide from selection without breaking FK constraints
    @Column(nullable = false)
    private boolean isActive = true;

    public Category(User user, String name, String icon, Boolean isActive) {
        this.user = user;
        this.name = name;
        this.icon = icon;
        this.isActive = isActive;
    }
}
