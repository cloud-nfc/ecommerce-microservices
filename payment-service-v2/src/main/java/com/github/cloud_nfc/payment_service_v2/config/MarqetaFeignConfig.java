package com.github.cloud_nfc.payment_service_v2.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.cloud_nfc.payment_service_v2.client.marqeta.MarqetaErrorDecoder;

import feign.Logger;
import feign.auth.BasicAuthRequestInterceptor;

// This automatically adds Authorization: Basic base64(apiKey:apiSecret) to every request
@Configuration
public class MarqetaFeignConfig {

	@Bean
	public BasicAuthRequestInterceptor basicAuthRequestInterceptor(
    		@Value("${marqeta.api-key}") String apiKey,
    		@Value("${marqeta.api-secret}") String apiSecret
    ) {
    	return new BasicAuthRequestInterceptor(apiKey, apiSecret);
    }
	
	@Bean
	public MarqetaErrorDecoder marqetaErrorDecoder(ObjectMapper mapper) {
		return new MarqetaErrorDecoder(mapper);
	}
	
	// Enable full logging level for feign
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }
}

