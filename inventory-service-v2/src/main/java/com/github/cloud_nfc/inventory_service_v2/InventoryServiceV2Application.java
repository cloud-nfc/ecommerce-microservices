package com.github.cloud_nfc.inventory_service_v2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
public class InventoryServiceV2Application {

	public static void main(String[] args) {
		SpringApplication.run(InventoryServiceV2Application.class, args);
	}

}
