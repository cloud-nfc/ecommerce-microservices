package com.github.cloud_nfc.payment_service_v2.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.cloud_nfc.payment_service_v2.dto.PaymentRequest;
import com.github.cloud_nfc.payment_service_v2.dto.PaymentResponse;
import com.github.cloud_nfc.payment_service_v2.service.PaymentService;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

	private PaymentService paymentService;
	private Logger log = LoggerFactory.getLogger(PaymentController.class);
	
	@Autowired
	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}
	
	@PostMapping("/authorize")
	public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
		log.info("Recieved request for processiing payment [orderId={}, idempotencyKey={}, amount={}]",
				request.getOrderId(),
				request.getIdempotencyKey(),
				request.getAmount()
			);
		PaymentResponse response = paymentService.processPayment(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
}
