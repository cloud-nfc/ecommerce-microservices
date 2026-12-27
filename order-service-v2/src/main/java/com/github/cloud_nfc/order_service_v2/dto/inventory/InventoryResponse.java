package com.github.cloud_nfc.order_service_v2.dto.inventory;

import java.time.Instant;
import java.util.List;

public class InventoryResponse {

	private boolean allItemsAvailable;
	private String itemsReservationStatus;
	private Instant expiresAt;
	private List<ItemStatus> products;
	
	public InventoryResponse() {
	}

	public InventoryResponse(boolean allItemsAvailable, String itemsReservationStatus, Instant expiresAt, List<ItemStatus> products) {
		this.allItemsAvailable = allItemsAvailable;
		this.itemsReservationStatus = itemsReservationStatus;
		this.expiresAt = expiresAt;
		this.products = products;
	}

	public boolean isAllItemsAvailable() {
		return allItemsAvailable;
	}

	public void setAllItemsAvailable(boolean allItemsAvailable) {
		this.allItemsAvailable = allItemsAvailable;
	}

	public String getItemsReservationStatus() {
		return itemsReservationStatus;
	}

	public void setItemsReservationStatus(String itemsReservationStatus) {
		this.itemsReservationStatus = itemsReservationStatus;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(Instant expiresAt) {
		this.expiresAt = expiresAt;
	}

	public List<ItemStatus> getProducts() {
		return products;
	}

	public void setProducts(List<ItemStatus> products) {
		this.products = products;
	}

	@Override
	public String toString() {
		return "InventoryResponse [allItemsAvailable=" + allItemsAvailable + ", itemsReservationStatus="
				+ itemsReservationStatus + ", expiresAt=" + expiresAt + ", products=" + products + "]";
	}

}

