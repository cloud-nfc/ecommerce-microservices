package com.github.cloud_nfc.product_service.exception;

import java.time.Instant;

public class ProductErrorResponse {

	//best practice to use Instant as timestamp is in UTC
	private Instant timestamp;
	private String msg;
	private int httpStatusCode;
	
	public ProductErrorResponse(Instant timestamp, String msg, int httpStatusCode) {
		this.timestamp = timestamp;
		this.msg = msg;
		this.httpStatusCode = httpStatusCode;
	}
	
	public ProductErrorResponse() {
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public int getHttpStatusCode() {
		return httpStatusCode;
	}

	public void setHttpStatusCode(int httpStatusCode) {
		this.httpStatusCode = httpStatusCode;
	}

	@Override
	public String toString() {
		return "ProductErrorResponse [timestamp=" + timestamp + ", msg=" + msg + ", httpStatusCode=" + httpStatusCode
				+ "]";
	}
	
}
