package com.github.cloud_nfc.inventory_service_v2;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class InventoryServiceV2ApplicationTests {

	@Test
	void contextLoads() {
	}

}
