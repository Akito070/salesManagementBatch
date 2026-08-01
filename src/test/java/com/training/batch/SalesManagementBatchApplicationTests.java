package com.training.batch;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "spring.batch.job.enabled=false")
class SalesManagementBatchApplicationTests {

	/**
	 * Spring のアプリケーションコンテキストが起動できることを確認する。
	 */
	@Test
	void contextLoads() {
	}

}
