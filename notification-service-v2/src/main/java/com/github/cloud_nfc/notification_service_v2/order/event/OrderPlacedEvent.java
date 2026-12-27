package com.github.cloud_nfc.notification_service_v2.order.event;


public class OrderPlacedEvent {

	private long orderId;
	private String email;

	public OrderPlacedEvent () {
		
	}
	
	public OrderPlacedEvent(long orderId, String email) {
		this.orderId = orderId;
		this.email = email;
	}

	public long getOrderId() {
		return orderId;
	}

	public void setOrderId(long orderId) {
		this.orderId = orderId;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	
	
}
