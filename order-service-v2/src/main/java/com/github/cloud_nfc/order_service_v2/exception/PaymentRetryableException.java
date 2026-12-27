package com.github.cloud_nfc.order_service_v2.exception;

public class PaymentRetryableException extends RuntimeException {

	public PaymentRetryableException(String message) {
		super(message);
	}

}
