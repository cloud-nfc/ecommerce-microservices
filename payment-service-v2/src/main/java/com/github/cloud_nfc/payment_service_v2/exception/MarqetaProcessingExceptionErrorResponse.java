package com.github.cloud_nfc.payment_service_v2.exception;

import java.time.Instant;

public class MarqetaProcessingExceptionErrorResponse {
	
	private int httpStatusCode;
	private String msg;
	private boolean retryable; 
	private Instant timestamp;
	private String errorCode;
	
	public MarqetaProcessingExceptionErrorResponse() {
		
	}
	
	public MarqetaProcessingExceptionErrorResponse(int httpStatusCode, String msg, boolean retryable, String errorCode, Instant timestamp) {
		this.httpStatusCode = httpStatusCode;
		this.msg = msg;
		this.retryable = retryable;
		this.errorCode = errorCode;
		this.timestamp = timestamp;
	}

	public int getHttpStatusCode() {
		return httpStatusCode;
	}

	public void setHttpStatusCode(int httpStatusCode) {
		this.httpStatusCode = httpStatusCode;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}

	public boolean isRetryable() {
		return retryable;
	}

	public void setRetryable(boolean retryable) {
		this.retryable = retryable;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

}
