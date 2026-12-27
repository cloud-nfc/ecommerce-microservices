package com.github.cloud_nfc.order_service_v2.exception;

public class OrderNotFoundException extends RuntimeException {

	public OrderNotFoundException(String msg) {
		super(msg);
	}
}
