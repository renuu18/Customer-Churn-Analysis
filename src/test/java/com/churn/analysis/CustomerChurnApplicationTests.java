package com.churn.analysis;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
class CustomerChurnApplicationTests {

    @Test
    void contextLoads() {
        // Verifies Spring context loads successfully
    }
}
