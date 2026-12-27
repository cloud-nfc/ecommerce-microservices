package com.github.cloud_nfc.order_service_v2.config.feign;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.cloud_nfc.order_service_v2.client.inventory.InventoryErrorDecoder;

// Configure Feign to use the decoder
@Configuration
public class InventoryFeignConfig {
	@Bean
	public InventoryErrorDecoder inventoryErrorDecoder(ObjectMapper mapper) {
		return new InventoryErrorDecoder(mapper);
	}
}
	