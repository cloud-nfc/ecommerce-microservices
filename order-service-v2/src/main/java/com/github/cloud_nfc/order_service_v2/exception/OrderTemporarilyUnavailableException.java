package com.github.cloud_nfc.order_service_v2.exception;

public class OrderTemporarilyUnavailableException extends RuntimeException{

	public OrderTemporarilyUnavailableException(String message) {
		super(message);
	}
}
