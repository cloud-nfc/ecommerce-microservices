package com.github.cloud_nfc.payment_service_v2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class PaymentServiceV2Application {

	public static void main(String[] args) {
		SpringApplication.run(PaymentServiceV2Application.class, args);
	}

}
