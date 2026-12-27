package com.github.cloud_nfc.inventory_service_v2.dto;

public class InventoryRequest {

	private String productId;
	private int quantity;
	private long orderId;
	
	public InventoryRequest () {
	}
	
	public InventoryRequest(String productId, int quantity, long orderId) {
		this.productId = productId;
		this.quantity = quantity;
		this.orderId = orderId;
	}

	public String getProductId() {
		return productId;
	}
	
	public void setProductId(String productId) {
		this.productId = productId;
	}
	
	public int getQuantity() {
		return quantity;
	}
	
	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public long getOrderId() {
		return orderId;
	}

	public void setOrderId(long orderId) {
		this.orderId = orderId;
	}
	
	
}
