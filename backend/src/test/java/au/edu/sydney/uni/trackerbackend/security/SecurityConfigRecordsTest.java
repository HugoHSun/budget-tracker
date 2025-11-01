package au.edu.sydney.uni.trackerbackend.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigRecordsTest {

    @Test
    void testCorsPropsRecord() {
        CorsProps corsProps = new CorsProps("http://localhost:3000");
        assertEquals("http://localhost:3000", corsProps.allowedOrigins());
    }

    @Test
    void testJwtPropsRecord() {
        JwtProps props = new JwtProps("issuer", "secret", 900, 604800);
        assertEquals("issuer", props.issuer());
        assertEquals("secret", props.secret());
        assertEquals(900, props.accessTtlSeconds());
        assertEquals(604800, props.refreshTtlSeconds());
    }
}
