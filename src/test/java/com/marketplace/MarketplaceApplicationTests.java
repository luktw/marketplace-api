package com.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Minimal smoke test to verify Spring Boot application context loads successfully.
 * This test ensures basic configuration is valid and all beans can be initialized.
 */
@SpringBootTest
class MarketplaceApplicationTests {

	@Test
	void shouldLoadApplicationContext() {
		// This test passes if the Spring context loads without errors
		// Serves as a smoke test for application configuration
	}

}
