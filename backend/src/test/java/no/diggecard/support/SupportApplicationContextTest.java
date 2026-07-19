package no.diggecard.support;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "app.storage.csv-path=target/context-test-support-tickets.csv"
)
class SupportApplicationContextTest {
    @Test
    void contextLoads() {
        // Spring Boot verifies controller, service and CSV repository wiring at startup.
    }
}
