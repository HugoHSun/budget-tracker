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

    // @Test
    // void contextLoads() {
    // // ensure that the Spring application context can be loaded
    // // also ensure all beans created properly
    // }

    // @Test
    // void mainMethodTest() {
    // // main method can be called without exceptions throwing
    // try {
    // BackendApplication.main(new String[] {});
    // } catch (Exception e) {
    // // blah blah - basically class needs to load normally
    // }
    // }
}