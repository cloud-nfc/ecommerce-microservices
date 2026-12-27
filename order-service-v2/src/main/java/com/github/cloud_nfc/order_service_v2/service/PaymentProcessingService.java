package com.github.cloud_nfc.order_service_v2.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.github.cloud_nfc.order_service_v2.client.payment.PaymentClient;
import com.github.cloud_nfc.order_service_v2.dto.payment.PaymentRequest;
import com.github.cloud_nfc.order_service_v2.dto.payment.PaymentResponse;

import io.github.resilience4j.retry.annotation.Retry;

@Service
public class PaymentProcessingService {

	private final Logger log = LoggerFactory.getLogger(PaymentProcessingService.class);
	private final PaymentClient paymentClient;

	@Autowired
	public PaymentProcessingService(PaymentClient paymentClient) {
		this.paymentClient = paymentClient;
	}
	
	@Retry(name = "paymentService")//, fallbackMethod = "paymentFallback")
	public PaymentResponse processPayment(PaymentRequest paymentRequest) {
		log.info("Processing Payment for orderId = {}", paymentRequest.getOrderId());
	    PaymentResponse payment = paymentClient.processPayment(paymentRequest);
	    return payment;
	}
/*	
	public Order paymentFallback(PaymentRequest paymentRequest, Order order, Exception ex) {

	    log.error("Payment retry exhausted for order {}", order.getId(), ex);

//	    orderPersistenceService.updateOrderStatus(order, "PAYMENT_PENDING");

	    return order;
	}
*/
}
