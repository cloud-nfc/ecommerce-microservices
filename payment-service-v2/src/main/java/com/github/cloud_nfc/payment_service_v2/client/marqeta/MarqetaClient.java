package com.github.cloud_nfc.payment_service_v2.client.marqeta;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.github.cloud_nfc.payment_service_v2.config.MarqetaFeignConfig;
import com.github.cloud_nfc.payment_service_v2.dto.MarqetaAuthRequest;
import com.github.cloud_nfc.payment_service_v2.dto.MarqetaAuthResponse;


@FeignClient(
		value="marqeta", 
		url = "${marqeta.base.url}",
		configuration = MarqetaFeignConfig.class //Update Feign Client to use MarqetaFeignConfig.java
)
public interface MarqetaClient {
	@PostMapping("simulations/cardtransactions/authorization")
	MarqetaAuthResponse authorize(@RequestBody MarqetaAuthRequest request, @RequestHeader("Idempotency-Key") String idempotencyKeyString);
}

