package com.github.cloud_nfc.notification_service_v2;

import org.springframework.boot.SpringApplication;

public class TestNotificationServiceV2Application {

	public static void main(String[] args) {
		SpringApplication.from(NotificationServiceV2Application::main).with(TestcontainersConfiguration.class).run(args);
	}

}
