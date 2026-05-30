package com.retailer.rewards;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test that verifies the Spring application context starts successfully.
 *
 * <p>A failure here typically indicates a misconfigured bean, a missing
 * dependency, or an invalid property, and should be investigated before
 * running the integration tests.</p>
 */
@SpringBootTest
class RewardsApplicationTests {

    /**
     * Asserts that the entire Spring context loads without throwing an exception.
     */
    @Test
    void contextLoads() {
        // Passes as long as the application context starts without errors.
    }
}
