package com.github.cloud_nfc.order_service_v2.exception;

import java.util.List;

import com.github.cloud_nfc.order_service_v2.dto.inventory.ItemStatus;

public class InsufficientStockException extends RuntimeException {
	
	private List<ItemStatus> products;

	public InsufficientStockException(List<ItemStatus> products) {
		super("Insufficient stock for one or more items");
		this.products = products;
	}

	public List<ItemStatus> getProducts() {
		return products;
	}

	public void setProducts(List<ItemStatus> products) {
		this.products = products;
	}
}
