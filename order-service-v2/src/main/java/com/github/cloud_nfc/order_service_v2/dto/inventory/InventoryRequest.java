package com.github.cloud_nfc.order_service_v2.dto.inventory;

public class InventoryRequest {

	private long orderId;
	private String productId;
	private int quantity;
	
	public InventoryRequest () {
	}
	
	public InventoryRequest(long orderId, String productId, int quantity) {
		this.orderId = orderId;
		this.productId = productId;
		this.quantity = quantity;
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
