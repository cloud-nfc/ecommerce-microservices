package com.github.cloud_nfc.notification_service_v2.config.kafka;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.transaction.UnexpectedRollbackException;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfig {

	@Bean
	public DefaultErrorHandler errorHandler() {
	    DefaultErrorHandler handler =
	        new DefaultErrorHandler(new FixedBackOff(2000, 3));

	    // Kafka will not retry calling the listener when the following exception occurs.
	    // Kafka should only retry on exceptions that should be categorized as retryable
        handler.addNotRetryableExceptions(UnexpectedRollbackException.class);

	    return handler;
	}
}
