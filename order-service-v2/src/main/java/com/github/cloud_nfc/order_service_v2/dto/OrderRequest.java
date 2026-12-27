package com.github.cloud_nfc.order_service_v2.dto;

import java.math.BigDecimal;
import java.util.List;

public class OrderRequest {

	private Long customerId;
	private String email;
	private String cardToken;
	
	private List<OrderItemRequest> itemList;

	public OrderRequest() {
	}

	public OrderRequest(Long customerId, String cardToken, List<OrderItemRequest> itemList) {
		this.customerId = customerId;
		this.cardToken = cardToken;
		this.itemList = itemList;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public List<OrderItemRequest> getItemList() {
		return itemList;
	}

	public void setItemList(List<OrderItemRequest> itemList) {
		this.itemList = itemList;
	}

	public String getCardToken() {
		return cardToken;
	}

	public void setCardToken(String cardToken) {
		this.cardToken = cardToken;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
}
