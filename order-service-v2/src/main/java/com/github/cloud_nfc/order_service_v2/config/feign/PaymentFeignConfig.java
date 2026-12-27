package com.github.cloud_nfc.order_service_v2.config.feign;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.cloud_nfc.order_service_v2.client.payment.PaymentErrorDecoder;

// Configure Feign to use the decoder
@Configuration
public class PaymentFeignConfig {
	@Bean
	public PaymentErrorDecoder paymentErrorDecoder(ObjectMapper mapper) {
		return new PaymentErrorDecoder(mapper);
	}
}
	