package au.edu.sydney.uni.trackerbackend.security;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OpenApiConfigTest {

    private final OpenApiConfig openApiConfig = new OpenApiConfig();

    @Test
    void testOpenAPIConfiguration() {
        // When
        OpenAPI openAPI = openApiConfig.openAPI();

        // Then
        assertNotNull(openAPI);
        assertNotNull(openAPI.getComponents());
        assertNotNull(openAPI.getSecurity());
        assertEquals(1, openAPI.getSecurity().size());
        assertTrue(openAPI.getSecurity().get(0).containsKey("bearer-jwt"));
    }

    @Test
    void testSecuritySchemeSetup() {
        // When
        OpenAPI openAPI = openApiConfig.openAPI();

        // Then
        var components = openAPI.getComponents();
        assertNotNull(components.getSecuritySchemes());
        assertTrue(components.getSecuritySchemes().containsKey("bearer-jwt"));

        SecurityScheme scheme = components.getSecuritySchemes().get("bearer-jwt");
        assertEquals(SecurityScheme.Type.HTTP, scheme.getType());
        assertEquals("bearer", scheme.getScheme());
        assertEquals("JWT", scheme.getBearerFormat());
    }

    @Test
    void testSecurityRequirement() {
        // When
        OpenAPI openAPI = openApiConfig.openAPI();

        // Then
        assertNotNull(openAPI.getSecurity());
        assertFalse(openAPI.getSecurity().isEmpty());

        var securityRequirement = openAPI.getSecurity().get(0);
        assertTrue(securityRequirement.containsKey("bearer-jwt"));
        assertNotNull(securityRequirement.get("bearer-jwt"));
    }

    @Test
    void testOpenAPIBeanCreation() {
        // Given & When
        OpenAPI openAPI1 = openApiConfig.openAPI();
        OpenAPI openAPI2 = openApiConfig.openAPI();

        // Then - Each call should return a new instance
        assertNotNull(openAPI1);
        assertNotNull(openAPI2);
        assertNotSame(openAPI1, openAPI2); // Different instances

        // But they should have the same configuration
        assertEquals(openAPI1.getSecurity().size(), openAPI2.getSecurity().size());
        assertEquals(openAPI1.getComponents().getSecuritySchemes().size(),
                openAPI2.getComponents().getSecuritySchemes().size());
    }
}