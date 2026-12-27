package com.github.cloud_nfc.order_service_v2.dto.inventory;

public class ItemStatus {
	
	private String productId;
	private Integer quantityShort;
	private boolean available;
	
	public ItemStatus() {
	}
	
	public ItemStatus(String productId, Integer quantityShort, boolean available) {
		this.productId = productId;
		this.quantityShort = quantityShort;
		this.available = available;
	}
	
	public static ItemStatus insufficientStock(String productId, int quantityShort) {
		return new ItemStatus(productId, quantityShort, false);
	}
	
	public static ItemStatus sufficientStock(String productId) {
		return new ItemStatus(productId, null, true);
	}
	
	public String getProductId() {
		return productId;
	}
	
	public void setProductId(String productId) {
		this.productId = productId;
	}
	
	public Integer getQuantityShort() {
		return quantityShort;
	}
	
	public void setQuantity(Integer quantityShort) {
		this.quantityShort = quantityShort;
	}

	public boolean isAvailable() {
		return available;
	}

	public void setAvailable(boolean available) {
		this.available = available;
	}

	@Override
	public String toString() {
		return "ItemStatus [productId=" + productId + ", quantityShort=" + quantityShort + ", available=" + available + "]";
	}
}
