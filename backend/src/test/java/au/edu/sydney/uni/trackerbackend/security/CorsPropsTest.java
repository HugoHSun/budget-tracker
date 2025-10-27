package au.edu.sydney.uni.trackerbackend.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CorsPropsTest {
    @Test
    void testAllowedOriginsGetter() {
        CorsProps props = new CorsProps("http://localhost:3000");
        assertEquals("http://localhost:3000", props.allowedOrigins());
    }
}
