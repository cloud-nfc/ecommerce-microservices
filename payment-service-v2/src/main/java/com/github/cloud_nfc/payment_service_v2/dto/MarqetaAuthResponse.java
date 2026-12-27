package com.github.cloud_nfc.payment_service_v2.dto;

public class MarqetaAuthResponse {

	private Transaction transaction;

	public MarqetaAuthResponse() {
		
	}
	
	public MarqetaAuthResponse(Transaction transaction) {
		super();
		this.transaction = transaction;
	}

	public Transaction getTransaction() {
		return transaction;
	}

	public void setTransaction(Transaction transaction) {
		this.transaction = transaction;
	}
}
