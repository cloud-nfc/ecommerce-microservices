package com.github.cloud_nfc.order_service_v2;

import org.springframework.boot.SpringApplication;

public class TestOrderServiceV2Application {

	public static void main(String[] args) {
		SpringApplication.from(OrderServiceV2Application::main).with(TestcontainersConfiguration.class).run(args);
	}

}
