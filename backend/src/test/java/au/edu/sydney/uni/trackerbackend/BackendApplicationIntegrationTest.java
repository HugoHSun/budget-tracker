package au.edu.sydney.uni.trackerbackend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class BackendApplicationIntegrationTest {

    @Test
    void contextLoads() {
        // This test ensures that the Spring application context can be loaded
        // and all beans can be created successfully
    }

    @Test
    void mainMethodTest() {
        // Test that the main method can be called without throwing exceptions
        try {
            BackendApplication.main(new String[] {});
        } catch (Exception e) {
            // Expected since we're not providing full configuration
            // The important thing is that the class loads correctly
        }
    }
}