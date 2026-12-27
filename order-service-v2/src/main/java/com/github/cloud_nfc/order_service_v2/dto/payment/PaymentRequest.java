package com.github.cloud_nfc.order_service_v2.dto.payment;

import java.math.BigDecimal;


public class PaymentRequest {

	private Long orderId;
	private BigDecimal amount;
	private String cardToken;
	private String idempotencyKey;

	public PaymentRequest() {
		
	}
	
	public PaymentRequest(Long orderId, BigDecimal amount, String cardToken, String idempotencyKey) {
		this.orderId = orderId;
		this.amount = amount;
		this.cardToken = cardToken;
		this.idempotencyKey = idempotencyKey;
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getCardToken() {
		return cardToken;
	}

	public void setCardToken(String cardToken) {
		this.cardToken = cardToken;
	}

	public String getIdempotencyKey() {
		return idempotencyKey;
	}

	public void setIdempotencyKey(String idempotencyKey) {
		this.idempotencyKey = idempotencyKey;
	}

	@Override
	public String toString() {
		return "PaymentRequest [orderId=" + orderId + ", amount=" + amount + ", cardToken=" + cardToken
				+ ", idempotencyKey=" + idempotencyKey + "]";
	}
	

}
