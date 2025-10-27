package au.edu.sydney.uni.trackerbackend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    void testCategoryConstructorWithAllParameters() {
        // Given
        User user = new User();
        String name = "Food";
        String icon = "🍕";
        boolean isActive = true;

        // When
        Category category = new Category(user, name, icon, isActive);

        // Then
        assertEquals(user, category.getUser());
        assertEquals(name, category.getName());
        assertEquals(icon, category.getIcon());
        assertTrue(category.isActive());
    }

    @Test
    void testCategoryNoArgsConstructor() {
        // When
        Category category = new Category();

        // Then
        assertNotNull(category);
        assertTrue(category.isActive()); // Default value
    }

    @Test
    void testCategorySettersAndGetters() {
        // Given
        Category category = new Category();
        User user = new User();
        String name = "Transportation";
        String icon = "🚗";
        boolean isActive = false;

        // When
        category.setUser(user);
        category.setName(name);
        category.setIcon(icon);
        category.setActive(isActive);

        // Then
        assertEquals(user, category.getUser());
        assertEquals(name, category.getName());
        assertEquals(icon, category.getIcon());
        assertFalse(category.isActive());
    }

    @Test
    void testCategoryDefaultActiveState() {
        // When
        Category category = new Category();

        // Then
        assertTrue(category.isActive());
    }

    @Test
    void testCategoryWithNullUser() {
        // Given
        String name = "Preset Category";
        String icon = "⭐";
        boolean isActive = true;

        // When
        Category category = new Category(null, name, icon, isActive);

        // Then
        assertNull(category.getUser());
        assertEquals(name, category.getName());
        assertEquals(icon, category.getIcon());
        assertTrue(category.isActive());
    }

    @Test
    void testCategoryInheritanceFromBaseModel() {
        // Given
        Category category = new Category();

        // Then
        assertInstanceOf(BaseModel.class, category);
    }
}