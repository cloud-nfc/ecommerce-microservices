package com.github.cloud_nfc.payment_service_v2.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="payments")
public class Payment {
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;
	
	@Column(name = "order_id")
	private Long orderId;

	@Column(name = "idempotency_key")
	private String idempotentKey;
	
	@Column(name = "external_txn_id")
	private String marqetaTransactionId;
	
	@Column(name = "status")
	private String paymentStatus;
	
	@Column(name = "failure_reason")
	private String failureReason;

	@Column(name = "created_at")
	private Instant createdAt;

	@Column(name = "updated_at")
	private Instant updatedAt;

	@Column(name = "amount")
	private BigDecimal amount;

	public Payment() {
		
	}

	public Payment(Long orderId, String idempotentKey, String marqetaTransactionId, String paymentStatus,
			Instant createdAt, Instant updatedAt, BigDecimal amount, String failureReason) {
		this.orderId = orderId;
		this.idempotentKey = idempotentKey;
		this.marqetaTransactionId = marqetaTransactionId;
		this.paymentStatus = paymentStatus;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
		this.amount = amount;
		this.failureReason = failureReason;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public String getIdempotentKey() {
		return idempotentKey;
	}

	public void setIdempotentKey(String idempotentKey) {
		this.idempotentKey = idempotentKey;
	}

	public String getMarqetaTransactionId() {
		return marqetaTransactionId;
	}

	public void setMarqetaTransactionId(String marqetaTransactionId) {
		this.marqetaTransactionId = marqetaTransactionId;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getFailureReason() {
		return failureReason;
	}

	public void setFailureReason(String failureReason) {
		this.failureReason = failureReason;
	}

	@Override
	public String toString() {
		return "Payment [id=" + id + ", orderId=" + orderId + ", idempotentKey=" + idempotentKey
				+ ", marqetaTransactionId=" + marqetaTransactionId + ", paymentStatus=" + paymentStatus
				+ ", failureReason=" + failureReason + ", createdAt=" + createdAt + ", updatedAt=" + updatedAt
				+ ", amount=" + amount + "]";
	}
}
