package au.edu.sydney.uni.trackerbackend.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CategoryResTest {

    @Test
    void testCategoryResConstructorAndGetters() {
        // Given
        Long id = 1L;
        String name = "Food";
        String icon = "🍕";
        boolean preset = true;

        // When
        CategoryRes categoryRes = new CategoryRes(id, name, icon, preset, true);

        // Then
        assertEquals(id, categoryRes.id());
        assertEquals(name, categoryRes.name());
        assertEquals(icon, categoryRes.icon());
        assertTrue(categoryRes.preset());
    }

    @Test
    void testCategoryResWithNullIcon() {
        // Given
        Long id = 2L;
        String name = "Transportation";
        String icon = null;
        boolean preset = false;

        // When
        CategoryRes categoryRes = new CategoryRes(id, name, icon, preset, true);

        // Then
        assertEquals(id, categoryRes.id());
        assertEquals(name, categoryRes.name());
        assertNull(categoryRes.icon());
        assertFalse(categoryRes.preset());
    }

    @Test
    void testCategoryResEquality() {
        // Given
        CategoryRes categoryRes1 = new CategoryRes(1L, "Food", "🍕", true, true);
        CategoryRes categoryRes2 = new CategoryRes(1L, "Food", "🍕", true, true);

        // Then
        assertEquals(categoryRes1, categoryRes2);
        assertEquals(categoryRes1.hashCode(), categoryRes2.hashCode());
    }

    @Test
    void testCategoryResInequality() {
        // Given
        CategoryRes categoryRes1 = new CategoryRes(1L, "Food", "🍕", true, true);
        CategoryRes categoryRes2 = new CategoryRes(2L, "Transportation", "🚗", false, true);

        // Then
        assertNotEquals(categoryRes1, categoryRes2);
    }
}