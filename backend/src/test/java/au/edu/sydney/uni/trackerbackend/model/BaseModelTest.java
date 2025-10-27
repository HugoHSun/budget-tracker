package au.edu.sydney.uni.trackerbackend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BaseModelTest {

    @Test
    void testIdGetterReflection() throws Exception {
        BaseModel model = new BaseModel() {
        };
        var field = model.getClass().getSuperclass().getDeclaredField("id");
        field.setAccessible(true);
        field.set(model, 42L);
        assertEquals(42L, model.getId());
    }

    @Test
    void testEqualsAndHashCode() throws Exception {
        BaseModel m1 = new BaseModel() {
        };
        BaseModel m2 = new BaseModel() {
        };
        var field = m1.getClass().getSuperclass().getDeclaredField("id");
        field.setAccessible(true);
        field.set(m1, 1L);
        field.set(m2, 1L);
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());
        field.set(m2, 2L);
        assertNotEquals(m1, m2);
    }

    @Test
    void testToString() throws Exception {
        BaseModel model = new BaseModel() {
        };
        var field = model.getClass().getSuperclass().getDeclaredField("id");
        field.setAccessible(true);
        field.set(model, 99L);
        assertTrue(model.toString().contains("99"));
    }
}
