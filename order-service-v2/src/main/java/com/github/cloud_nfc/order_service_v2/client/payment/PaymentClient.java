package com.github.cloud_nfc.order_service_v2.client.payment;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.github.cloud_nfc.order_service_v2.config.feign.PaymentFeignConfig;
import com.github.cloud_nfc.order_service_v2.dto.payment.PaymentRequest;
import com.github.cloud_nfc.order_service_v2.dto.payment.PaymentResponse;

@FeignClient(
        value = "payment-service-v2",
//        url = "${payment.service.url}", // we're using Eureka Naming service for service discovery.  No need to hardcode url.
        configuration = PaymentFeignConfig.class
)
public interface PaymentClient {

	@PostMapping("/api/payment/authorize")
	PaymentResponse processPayment(@RequestBody PaymentRequest request);
}
