package com.github.cloud_nfc.order_service_v2.dto;

import java.math.BigDecimal;

public class OrderItemResponse {

	private String productId;
	private String productName;
	private BigDecimal productPrice;
	private int quantity;
	private BigDecimal subTotal;
	
	public OrderItemResponse() {
	}
	
	public OrderItemResponse(String productId, String productName, BigDecimal productPrice, int quantity,
			BigDecimal subTotal) {
		this.productId = productId;
		this.productName = productName;
		this.productPrice = productPrice;
		this.quantity = quantity;
		this.subTotal = subTotal;
	}

	public String getProductId() {
		return productId;
	}
	
	public void setProductId(String productId) {
		this.productId = productId;
	}
	
	public String getProductName() {
		return productName;
	}
	
	public void setProductName(String productName) {
		this.productName = productName;
	}
	
	public BigDecimal getProductPrice() {
		return productPrice;
	}
	
	public void setProductPrice(BigDecimal productPrice) {
		this.productPrice = productPrice;
	}
	
	public int getQuantity() {
		return quantity;
	}
	
	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
	
	public BigDecimal getSubTotal() {
		return subTotal;
	}
	
	public void setSubTotal(BigDecimal subTotal) {
		this.subTotal = subTotal;
	}
}
