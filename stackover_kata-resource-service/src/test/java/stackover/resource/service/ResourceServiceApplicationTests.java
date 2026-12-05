package stackover.resource.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = SpringSimpleContextTest.PostgresInitializer.class)
class ResourceServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
