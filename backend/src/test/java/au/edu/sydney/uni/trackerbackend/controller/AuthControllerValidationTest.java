package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.controller.AuthController.*;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AuthControllerValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testRegisterReqValidInput() {
        // Given
        RegisterReq req = new RegisterReq("john@example.com", "John", "Doe", "password123");

        // When
        Set<ConstraintViolation<RegisterReq>> violations = validator.validate(req);

        // Then
        assertTrue(violations.isEmpty(), "Valid RegisterReq should have no violations");
        assertEquals("john@example.com", req.email());
        assertEquals("John", req.firstName());
        assertEquals("Doe", req.lastName());
        assertEquals("password123", req.password());
    }

    @Test
    void testRegisterReqBlankFirstName() {
        // Given
        RegisterReq req = new RegisterReq("john@example.com", "", "Doe", "password123");

        // When
        Set<ConstraintViolation<RegisterReq>> violations = validator.validate(req);

        // Then
        assertFalse(violations.isEmpty(), "Blank first name should cause validation violations");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("firstName")));
    }

    @Test
    void testRegisterReqInvalidEmail() {
        // Given
        RegisterReq req = new RegisterReq("invalid-email", "John", "Doe", "password123");

        // When
        Set<ConstraintViolation<RegisterReq>> violations = validator.validate(req);

        // Then
        assertFalse(violations.isEmpty(), "Invalid email should cause validation violations");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    void testRegisterReqShortPassword() {
        // Given
        RegisterReq req = new RegisterReq("john@example.com", "John", "Doe", "123");

        // When
        Set<ConstraintViolation<RegisterReq>> violations = validator.validate(req);

        // Then
        assertFalse(violations.isEmpty(), "Short password should cause validation violations");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void testLoginReqValidInput() {
        // Given
        LoginReq req = new LoginReq("john@example.com", "password123");

        // When
        Set<ConstraintViolation<LoginReq>> violations = validator.validate(req);

        // Then
        assertTrue(violations.isEmpty(), "Valid LoginReq should have no violations");
        assertEquals("john@example.com", req.email());
        assertEquals("password123", req.password());
    }

    @Test
    void testLoginReqInvalidEmail() {
        // Given
        LoginReq req = new LoginReq("invalid-email", "password123");

        // When
        Set<ConstraintViolation<LoginReq>> violations = validator.validate(req);

        // Then
        assertFalse(violations.isEmpty(), "Invalid email should cause validation violations");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    void testLoginReqBlankPassword() {
        // Given
        LoginReq req = new LoginReq("john@example.com", "");

        // When
        Set<ConstraintViolation<LoginReq>> violations = validator.validate(req);

        // Then
        assertFalse(violations.isEmpty(), "Blank password should cause validation violations");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void testUserResRecord() {
        // Given
        UserRes userRes = new UserRes(1L, "john@example.com", "John", "Doe", "John Doe", Set.of("USER"));

        // When & Then
        assertEquals(1L, userRes.id());
        assertEquals("john@example.com", userRes.email());
        assertEquals("John", userRes.firstName());
        assertEquals("Doe", userRes.lastName());
        assertEquals("John Doe", userRes.name());
        assertEquals(Set.of("USER"), userRes.roles());
    }

    @Test
    void testRegisterResRecord() {
        // Given
        UserRes user = new UserRes(1L, "john@example.com", "John", "Doe", "John Doe", Set.of("USER"));
        RegisterRes registerRes = new RegisterRes(user);

        // When & Then
        assertEquals(user, registerRes.user());
        assertEquals(1L, registerRes.user().id());
        assertEquals("john@example.com", registerRes.user().email());
    }

    @Test
    void testLoginResRecord() {
        // Given
        UserRes user = new UserRes(1L, "john@example.com", "John", "Doe", "John Doe", Set.of("USER"));
        LoginRes loginRes = new LoginRes("access-token", user);

        // When & Then
        assertEquals("access-token", loginRes.accessToken());
        assertEquals(user, loginRes.user());
        assertEquals(1L, loginRes.user().id());
        assertEquals("john@example.com", loginRes.user().email());
    }

    @Test
    void testRefreshResRecord() {
        // Given
        RefreshRes refreshRes = new RefreshRes("new-access-token");

        // When & Then
        assertEquals("new-access-token", refreshRes.accessToken());
    }
}