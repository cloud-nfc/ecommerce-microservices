package com.github.cloud_nfc.order_service_v2.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    
    @Column(name="status")
    private String status;
    
    @Column(name="customer_id", nullable = false)
    private Long customerId;
    
    @Column(name="email")
    private String email;
    
    @Column(name="create_date", nullable = false)
    private Instant createDate;
    
    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    // One order can have many items
    @OneToMany(
    	mappedBy = "order",
    	cascade = CascadeType.ALL,
    	orphanRemoval = true
    )
    List<OrderItem> orderItems = new ArrayList<>();
    
    public Order() {
    }
    
    public Order(Long customerId) {
		this.customerId = customerId;
		createDate = Instant.now();
		totalAmount = BigDecimal.ZERO;
		status = "PENDING";
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public List<OrderItem> getOrderItems() {
		return orderItems;
	}

	public void setOrderItems(List<OrderItem> orderItems) {
		this.orderItems = orderItems;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	
	public void addItems(List<OrderItem> items) {
		
		for(OrderItem item : items) {
			item.setOrder(this); //sets OrderItem.Order to point to this Order class.
			orderItems.add(item);
		}
		recalculateTotal();
	}
	
	private void recalculateTotal() {
		totalAmount = totalAmount.ZERO;
		for(OrderItem item : orderItems)  {
			totalAmount = totalAmount.add(item.getSubTotal());
		}
	}
}
