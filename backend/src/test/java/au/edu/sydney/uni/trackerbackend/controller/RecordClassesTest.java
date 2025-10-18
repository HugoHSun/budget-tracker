package au.edu.sydney.uni.trackerbackend.controller;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class RecordClassesTest {

    @Test
    void testCategoryCreateReq() {
        // Test the CategoryCreateReq record
        CategoryController.CategoryCreateReq req = new CategoryController.CategoryCreateReq("Food", "🍔");

        assertEquals("Food", req.name());
        assertEquals("🍔", req.icon());

        // Test equals and hashCode
        CategoryController.CategoryCreateReq req2 = new CategoryController.CategoryCreateReq("Food", "🍔");
        assertEquals(req, req2);
        assertEquals(req.hashCode(), req2.hashCode());
        assertNotNull(req.toString());
    }

    @Test
    void testCategoryCreateReqWithNullIcon() {
        CategoryController.CategoryCreateReq req = new CategoryController.CategoryCreateReq("Food", null);

        assertEquals("Food", req.name());
        assertNull(req.icon());
    }

    @Test
    void testAuthControllerLoginReq() {
        AuthController.LoginReq req = new AuthController.LoginReq("test@example.com", "password123");

        assertEquals("test@example.com", req.email());
        assertEquals("password123", req.password());

        // Test equals and hashCode
        AuthController.LoginReq req2 = new AuthController.LoginReq("test@example.com", "password123");
        assertEquals(req, req2);
        assertEquals(req.hashCode(), req2.hashCode());
        assertNotNull(req.toString());
    }

    @Test
    void testAuthControllerRegisterReq() {
        AuthController.RegisterReq req = new AuthController.RegisterReq("john@example.com", "John", "Doe",
                "password123");

        assertEquals("john@example.com", req.email());
        assertEquals("John", req.firstName());
        assertEquals("Doe", req.lastName());
        assertEquals("password123", req.password());

        // Test equals and hashCode
        AuthController.RegisterReq req2 = new AuthController.RegisterReq("john@example.com", "John", "Doe",
                "password123");
        assertEquals(req, req2);
        assertEquals(req.hashCode(), req2.hashCode());
        assertNotNull(req.toString());
    }

    @Test
    void testAuthControllerLoginRes() {
        AuthController.UserRes user = new AuthController.UserRes(1L, "john@example.com", "John", "Doe", "John Doe",
                Set.of("USER"));
        AuthController.LoginRes res = new AuthController.LoginRes("token123", user);

        assertEquals("token123", res.accessToken());
        assertEquals(user, res.user());

        // Test equals and hashCode
        AuthController.LoginRes res2 = new AuthController.LoginRes("token123", user);
        assertEquals(res, res2);
        assertEquals(res.hashCode(), res2.hashCode());
        assertNotNull(res.toString());
    }

    @Test
    void testAuthControllerRegisterRes() {
        AuthController.UserRes user = new AuthController.UserRes(1L, "john@example.com", "John", "Doe", "John Doe",
                Set.of("USER"));
        AuthController.RegisterRes res = new AuthController.RegisterRes(user);

        assertEquals(user, res.user());

        // Test equals and hashCode
        AuthController.RegisterRes res2 = new AuthController.RegisterRes(user);
        assertEquals(res, res2);
        assertEquals(res.hashCode(), res2.hashCode());
        assertNotNull(res.toString());
    }

    @Test
    void testAuthControllerRefreshRes() {
        AuthController.RefreshRes res = new AuthController.RefreshRes("newtoken123");

        assertEquals("newtoken123", res.accessToken());

        // Test equals and hashCode
        AuthController.RefreshRes res2 = new AuthController.RefreshRes("newtoken123");
        assertEquals(res, res2);
        assertEquals(res.hashCode(), res2.hashCode());
        assertNotNull(res.toString());
    }

    @Test
    void testAuthControllerUserRes() {
        AuthController.UserRes res = new AuthController.UserRes(1L, "john@example.com", "John", "Doe", "John Doe",
                Set.of("USER"));

        assertEquals(1L, res.id());
        assertEquals("john@example.com", res.email());
        assertEquals("John", res.firstName());
        assertEquals("Doe", res.lastName());
        assertEquals("John Doe", res.name());
        assertEquals(Set.of("USER"), res.roles());

        // Test equals and hashCode
        AuthController.UserRes res2 = new AuthController.UserRes(1L, "john@example.com", "John", "Doe", "John Doe",
                Set.of("USER"));
        assertEquals(res, res2);
        assertEquals(res.hashCode(), res2.hashCode());
        assertNotNull(res.toString());
    }
}