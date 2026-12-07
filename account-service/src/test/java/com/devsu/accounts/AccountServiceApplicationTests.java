package com.devsu.accounts;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Kafka listeners are not started: the test must not consume (and commit) real customer events
 * meant for a running account-service in the same consumer group.
 */
@SpringBootTest(properties = "spring.kafka.listener.auto-startup=false")
class AccountServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
