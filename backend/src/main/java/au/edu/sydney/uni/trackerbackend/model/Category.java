package au.edu.sydney.uni.trackerbackend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(
    name = "categories",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_category_user_name",
            columnNames = {"user_id", "name"}
        )
    },
    indexes = {
        @Index(name = "idx_category_user_active_name", columnList = "user_id,is_active,name")
    }
)
@Entity
@Getter @Setter @NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Category extends BaseModel {

    /** NULL user => preset (global) category;
    non-null => user-own category */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(
        name = "user_id",
        foreignKey = @ForeignKey(name = "fk_category_user")
    )
    private User user;

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @Column(name = "icon", length = 32)
    private String icon;

    // Soft delete / hide from selection without breaking FK constraints
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public Category(User user, String name, String icon, boolean isActive) {
        this.user = user;
        this.name = name;
        this.icon = icon;
        this.isActive = isActive;
    }

    @PrePersist @PreUpdate
    private void normalize() {
        if (name != null) name = name.trim();
    }
}
