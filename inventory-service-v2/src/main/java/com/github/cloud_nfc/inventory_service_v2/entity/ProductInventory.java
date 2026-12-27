package com.github.cloud_nfc.inventory_service_v2.entity;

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
@Table(name="product_inventory")
public class ProductInventory {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;
	
	@Column(name = "sku_code")
	private String skuCode;
	
	@Column(name = "available")
	private int availableQuantity;
	
	@Column(name = "reserved")
	private Integer reservedQuantity;
	
    // One ProductInventory can have many reservations
    @OneToMany(
    	mappedBy = "productInventory",
    	cascade = CascadeType.ALL,
    	orphanRemoval = true
    )
    List<ProductReservation> productReservations = new ArrayList<>();
	
	public ProductInventory() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSkuCode() {
		return skuCode;
	}

	public void setSkuCode(String skuCode) {
		this.skuCode = skuCode;
	}

	public Integer getAvailableQuantity() {
		return availableQuantity;
	}

	public void setAvailableQuantity(int availableQuantity) {
		this.availableQuantity = availableQuantity;
	}

	public List<ProductReservation> getProductReservations() {
		return productReservations;
	}

	public void setProductReservation(List<ProductReservation> productReservations) {
		this.productReservations = productReservations;
	}

	public Integer getReservedQuantity() {
		return reservedQuantity;
	}

	public void setReservedQuantity(Integer reservedQuantity) {
		this.reservedQuantity = reservedQuantity;
	}

	public void addProductReservation(ProductReservation productReservation) {
		productReservation.setProductInventory(this);
		productReservations.add(productReservation);
	}
	
}
