package com.github.cloud_nfc.notification_service_v2.entity;

import java.time.Instant;

import org.hibernate.annotations.DynamicInsert;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
// We need to add this annotation since we don't want to include  processedAt when
// saving ProcessedOrders.  We are relying on mysql to insert the timestamp as defined
// when we created the table definition: `processed_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
@DynamicInsert 
@Table(name="processed_order_emails")
public class ProcessedOrders {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="id")
	private Long id;
	
    @Column(name="order_id")
	private Long orderId;
	
	@Column(name = "email")
	private String email;

	// We need to add this annotation since we don't want to include  processedAt when
	// saving ProcessedOrders.  We are relying on mysql to insert the timestamp as defined
	// when we created the table definition: `processed_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
	@Column(name="processed_at", insertable = false, updatable = false)
	private Instant processedAt;
	
	public ProcessedOrders() {
		
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Instant getProcessedAt() {
		return processedAt;
	}

	public void setProcessedAt(Instant processedAt) {
		this.processedAt = processedAt;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
}
