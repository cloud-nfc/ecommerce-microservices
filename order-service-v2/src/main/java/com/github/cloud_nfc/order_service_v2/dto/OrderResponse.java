package com.github.cloud_nfc.order_service_v2.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderResponse {

	private Long orderId;
	private Long customerId;
	private Instant createDate;
	private BigDecimal totalAmount;
	private List<OrderItemResponse> items;

	public OrderResponse() {
	}

	public OrderResponse(Long orderId, Long customerId, Instant createDate, BigDecimal totalAmount, List<OrderItemResponse> items) {
		this.orderId = orderId;
		this.customerId = customerId;
		this.createDate = createDate;
		this.totalAmount = totalAmount;
		this.items = items;
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public Instant getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Instant createDate) {
		this.createDate = createDate;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public List<OrderItemResponse> getItems() {
		return items;
	}

	public void setItems(List<OrderItemResponse> items) {
		this.items = items;
	}
	
}
