package com.github.cloud_nfc.inventory_service_v2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import com.github.cloud_nfc.inventory_service_v2.entity.ProductInventory;

import jakarta.persistence.LockModeType;

@Repository
public interface ProductInventoryRepository extends JpaRepository <ProductInventory, Long> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	public Optional<ProductInventory> findBySkuCode(String skuCode);
	
}
