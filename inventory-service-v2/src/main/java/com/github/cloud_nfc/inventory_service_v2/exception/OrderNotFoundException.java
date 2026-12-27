package com.github.cloud_nfc.inventory_service_v2.exception;

public class OrderNotFoundException extends RuntimeException {

	private String msg;
	
	public OrderNotFoundException() {
		
	}
	
	public OrderNotFoundException(String msg) {
		super(msg);
		this.msg = msg;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}
}
