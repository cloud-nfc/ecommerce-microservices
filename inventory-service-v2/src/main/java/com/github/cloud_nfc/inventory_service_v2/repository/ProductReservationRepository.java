package com.github.cloud_nfc.inventory_service_v2.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.github.cloud_nfc.inventory_service_v2.entity.ProductReservation;

import jakarta.persistence.LockModeType;

@Repository
public interface ProductReservationRepository extends JpaRepository <ProductReservation, Long> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from ProductReservation p where p.status='RESERVED' and p.expiresAt <= now()")
	public List<ProductReservation> findExpiredReservations();
	
	// SAME as above.  
	// Here we don't declare the query as spring data jpa will imnplement the query
	// based on the variable names
	/*
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	List<ProductReservation> findByStatusAndExpiresAtBefore(String status, Instant now);
	*/
	
	// find reservations for a given order
//	@Query("select p from ProductReservation p join fetch p.productInventory pi where p.orderId = :orderId and p.status in ('RESERVED', 'CONSUMED')") // <-- Join Fetch applies eager loading to product_inventory whenever this query is run 
	@Query("select p from ProductReservation p where p.orderId = :orderId and p.status in ('RESERVED', 'CONSUMED')")
	public List<ProductReservation> findProcessedReservationForOrder(@Param("orderId") long orderId);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from ProductReservation p where p.orderId = :orderId and p.status in ('RESERVED')")
	public List<ProductReservation> findReservedProductsForOrder(@Param("orderId") long orderId);

	@Query("select p from ProductReservation p where p.orderId = :orderId and p.status in ('CONSUMED')")
	public List<ProductReservation> findConsumedProductsForOrder(@Param("orderId") long orderId);
	
}
