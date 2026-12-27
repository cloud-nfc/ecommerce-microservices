package com.github.cloud_nfc.order_service_v2.exception;

import java.time.Instant;
import java.util.List;

import com.github.cloud_nfc.order_service_v2.dto.inventory.ItemStatus;

public class OrderErrorResponse {

	//best practice to use Instant as timestamp is in UTC
	private Instant timestamp;
	private String msg;
	private int httpStatusCode;
	private String errorCode;
	private List<ItemStatus> details;
	
	public OrderErrorResponse(Instant timestamp, String msg, int httpStatusCode, String errorCode, List<ItemStatus> details) {
		this.timestamp = timestamp;
		this.msg = msg;
		this.httpStatusCode = httpStatusCode;
		this.errorCode = errorCode;
		this.details = details;
	}
	
	public OrderErrorResponse() {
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

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public List<ItemStatus> getDetails() {
		return details;
	}

	public void setDetails(List<ItemStatus> details) {
		this.details = details;
	}

	@Override
	public String toString() {
		return "OrderErrorResponse [timestamp=" + timestamp + ", msg=" + msg + ", httpStatusCode=" + httpStatusCode
				+ ", errorCode=" + errorCode + ", details=" + details + "]";
	}

}
