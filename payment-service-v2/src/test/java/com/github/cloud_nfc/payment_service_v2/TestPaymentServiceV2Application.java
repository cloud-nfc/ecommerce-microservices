package com.github.cloud_nfc.payment_service_v2;

import org.springframework.boot.SpringApplication;

public class TestPaymentServiceV2Application {

	public static void main(String[] args) {
		SpringApplication.from(PaymentServiceV2Application::main).with(TestcontainersConfiguration.class).run(args);
	}

}
