package com.github.cloud_nfc.inventory_service_v2;

import org.springframework.boot.SpringApplication;

public class TestInventoryServiceV2Application {

	public static void main(String[] args) {
		SpringApplication.from(InventoryServiceV2Application::main).with(TestcontainersConfiguration.class).run(args);
	}

}
