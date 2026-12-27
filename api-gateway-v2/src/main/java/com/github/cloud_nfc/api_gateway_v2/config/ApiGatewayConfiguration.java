package com.github.cloud_nfc.api_gateway_v2.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiGatewayConfiguration {

	@Bean
	public RouteLocator gatewayRouter(RouteLocatorBuilder builder) {
		
		return builder.routes()
				.route(p -> p.path("/api/orders/**")
				.uri("lb://order-service-v2"))
				
				.route(p -> p.path("/api/payment/**")
				.uri("lb://payment-service-v2"))
				
				.route(p -> p.path("/api/inventory/**")
				.uri("lb://inventory-service-v2"))
				
				.route(p -> p.path("/api/notification/**")
				.uri("lb://notification-service-v2"))

				.route(p -> p.path("/signin/**")
				.uri("lb://authentication-service-v2"))
		.build();
	}
	
}
