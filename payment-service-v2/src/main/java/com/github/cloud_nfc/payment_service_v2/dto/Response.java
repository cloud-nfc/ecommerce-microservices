package com.github.cloud_nfc.payment_service_v2.dto;

public class Response {

	private String code;
	private String memo;
	
	public Response() {
		
	}

	public Response(String code, String memo) {
		this.code = code;
		this.memo = memo;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	@Override
	public String toString() {
		return "Response [code=" + code + ", memo=" + memo + "]";
	}



}
