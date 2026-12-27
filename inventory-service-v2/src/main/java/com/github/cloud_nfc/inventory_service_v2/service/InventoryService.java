package com.github.cloud_nfc.inventory_service_v2.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
//import jakarta.transaction.Transactional;
import org.springframework.transaction.annotation.Transactional;

import com.github.cloud_nfc.inventory_service_v2.dto.InventoryRequest;
import com.github.cloud_nfc.inventory_service_v2.dto.InventoryResponse;
import com.github.cloud_nfc.inventory_service_v2.dto.ItemStatus;
import com.github.cloud_nfc.inventory_service_v2.entity.ProductInventory;
import com.github.cloud_nfc.inventory_service_v2.entity.ProductReservation;
import com.github.cloud_nfc.inventory_service_v2.exception.InsufficientStockException;
import com.github.cloud_nfc.inventory_service_v2.exception.ProductNotFoundException;
import com.github.cloud_nfc.inventory_service_v2.exception.OrderNotFoundException;
import com.github.cloud_nfc.inventory_service_v2.repository.ProductInventoryRepository;
import com.github.cloud_nfc.inventory_service_v2.repository.ProductReservationRepository;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

@Service
public class InventoryService {
	
	private final ProductInventoryRepository inventoryRepository;
	private final ProductReservationRepository reservationRepository;
	private Logger log = LoggerFactory.getLogger(InventoryService.class);
	
	public static final String RESERVATION_CONSUMED = "CONSUMED";
	public static final String RESERVATION_EXPIRED = "EXPIRED";
	public static final String RESERVATION_RESERVED = "RESERVED";

	
	@Autowired
	public InventoryService(ProductInventoryRepository inventoryRepository, ProductReservationRepository reservationRepository) {
		this.inventoryRepository = inventoryRepository;
		this.reservationRepository = reservationRepository;
	}
	
	@Transactional
	//UNIQUE idempotency as a db constraint (order_id, sku_code, status='CONSUMED' or 'RESERVED')
	public InventoryResponse reserveItems(List<InventoryRequest> request) {
		// idempotency - we must check if order items have already been processed just in case the user double clicks on checkout or retry happens
		List<ProductReservation> existingReservation = reservationRepository.findProcessedReservationForOrder(request.get(0).getOrderId());
		
		// order items have already been processed
		if(existingReservation.size() > 0) {
			return mapDbReservationToInventoryResponse(existingReservation);
		}
		try {
			return reserveItemsHelper(request);
		}
		//race condition.
		catch(DataIntegrityViolationException ex) {
        	// Duplicate idempotency key → fetch existing record
			existingReservation = reservationRepository.findProcessedReservationForOrder(request.get(0).getOrderId());
			return mapDbReservationToInventoryResponse(existingReservation);
		}
	}
	
	private InventoryResponse mapDbReservationToInventoryResponse(List<ProductReservation> productReservations) {
		List<ItemStatus> itemStatus = new ArrayList<>();
		String reservationStatus = "";
		Instant itemHoldExpiry = null;
		for(ProductReservation processedReservation : productReservations) {	
			itemStatus.add(ItemStatus.sufficientStock(processedReservation.getProductInventory().getSkuCode()));
			reservationStatus = processedReservation.getStatus();
			itemHoldExpiry = processedReservation.getExpiresAt();
		}
		return new InventoryResponse(true, reservationStatus, itemHoldExpiry, itemStatus);
	}
	
	public InventoryResponse reserveItemsHelper(List<InventoryRequest> request) {
		Map<String, ProductInventory> productInventories = getStockLevels(request);
		List<ItemStatus> itemStatus = new ArrayList<>();
		
		log.info("Updatiing product_inventory and creating a soft reservation for this order {}", request.get(0).getOrderId());
		Instant orderExpiry = Instant.now().plus(5, ChronoUnit.MINUTES);
		for(InventoryRequest itemToReserve : request) {
			ProductInventory productInventory = productInventories.get(itemToReserve.getProductId());
			log.debug("product_inventory state before placiing soft reservation productId ={}, availableQuantity={}, quantityToReserve={}", 
					productInventory.getSkuCode(), productInventory.getAvailableQuantity(), itemToReserve.getQuantity());

			int dbReservedQuantity = productInventory.getReservedQuantity() != null ? productInventory.getReservedQuantity() : 0;
			int totalReserved = dbReservedQuantity + itemToReserve.getQuantity();

			//update number of reserved in product_inventory table
			productInventory.setReservedQuantity(totalReserved);

			log.debug("product_inventory state after placiing soft reservation productId ={}, availableQuantity={}, reservedQuantity={}", 
					productInventory.getSkuCode(), productInventory.getAvailableQuantity(), productInventory.getReservedQuantity());
			
			// create a new record in product_reservation to store which orderId reserved this item
			ProductReservation productReservation = new ProductReservation();
			productReservation.setQuantity(itemToReserve.getQuantity());
			productReservation.setOrderId(itemToReserve.getOrderId());
			productReservation.setStatus(RESERVATION_RESERVED);
			productReservation.setExpiresAt(orderExpiry);
			productInventory.addProductReservation(productReservation);

			log.debug("product_reservation state after soft reservation quantity={}, orderId={}, productId={}, status={}, expiresAt={}, ", 
					productReservation.getQuantity(), productReservation.getOrderId(), productReservation.getProductInventory().getId(), productReservation.getStatus(), productReservation.getExpiresAt());

			itemStatus.add(ItemStatus.sufficientStock(itemToReserve.getProductId()));
			
			inventoryRepository.save(productInventory);
		}
		return new InventoryResponse(true, RESERVATION_RESERVED, orderExpiry, itemStatus);
	}
	
	private Map<String, ProductInventory> getStockLevels(List<InventoryRequest> request) {
		log.info("Checking stock for {} items", request.size());
		boolean areAllItemsAvailable = true;

		Map<String, ProductInventory> products  = new HashMap<>();
		List<ItemStatus> invalidItems = new ArrayList<>();
		List<ItemStatus> itemsStatus = new ArrayList<>();

		//for each request, find the stock level
		for(InventoryRequest inventoryRequest : request) {
			boolean isAvailable = true;
			Optional<ProductInventory> prodInventory = inventoryRepository.findBySkuCode(inventoryRequest.getProductId());
			if(prodInventory.isEmpty()) {
				log.warn("Product {}: product not found", inventoryRequest.getProductId());
				invalidItems.add(ItemStatus.itemNotFound(inventoryRequest.getProductId()));
			}
			else {
				int stockQuantityReserved = prodInventory.get().getReservedQuantity() != null ? prodInventory.get().getReservedQuantity() : 0;
				int remainingStock = prodInventory.get().getAvailableQuantity() - stockQuantityReserved;
				isAvailable = remainingStock >= inventoryRequest.getQuantity() ? true : false;
				ItemStatus item = null;
				if(!isAvailable) {
					areAllItemsAvailable = false;
					int quantityShortage =  inventoryRequest.getQuantity() - remainingStock;
					item = ItemStatus.insufficientStock(inventoryRequest.getProductId(), quantityShortage);
					itemsStatus.add(item);
					log.warn("Product {}: stock insufficient (requested={}, available={})",
	                        item.getProductId(), inventoryRequest.getQuantity(), prodInventory.get().getAvailableQuantity());
				}
				else {
					log.info("Product {}: stock sufficient (requested={}, available={})",
							inventoryRequest.getProductId(), inventoryRequest.getQuantity(), prodInventory.get().getAvailableQuantity());
					products.put(prodInventory.get().getSkuCode(), prodInventory.get());
				}
			}
		}
		// check if item not found and throw exception
		if(invalidItems.size() > 0) {
			log.warn("Product not found in 1 or more of the order items");
			throw new ProductNotFoundException(invalidItems);
		}

		// check if stock of item(s) are not sufficient
		else if(!areAllItemsAvailable) {
			log.warn("Insufficient Stock in 1 or more of the order items");
			throw new InsufficientStockException(itemsStatus);
		}
		// create Inventory Request and store the list.
		log.info("Stock levels can satisfy order for all {} items", products.size());
		return products;
	}
	
	/*
	 * This method runs every 6 minutes to mutate status (update status). Ie. RESERVED -> EXPIRED
	 * product_reservation.status and decrement the product_inventory.reserved
	 */
	@Scheduled(fixedDelay = 60000) //60000ms = 1 min
	@SchedulerLock(
	    name = "releaseExpiredReservationsJob",
	    lockAtLeastFor = "PT1M", //fixedDelay = lockAtLeastFor guarantees only 1 task runs every 1 min across all pods
	    lockAtMostFor = "PT2M"  //lock is released in case pod crashes
	)	
	@Transactional
	public void releaseExpiredReservations() {
		List<ProductReservation> productReservation = reservationRepository.findExpiredReservations();
		
	    if(productReservation.isEmpty()) {
	        log.info("No expired reservations found.");
	        return;
	    }

	    log.info("Running releaseExpiredReservations job...");
	    
		for(ProductReservation reservation : productReservation) {
				
			// Mark reservation as expired
			reservation.setStatus(RESERVATION_EXPIRED);
				
			ProductInventory productInventory = reservation.getProductInventory();
			int updatedReservedQuantity = productInventory.getReservedQuantity() - reservation.getQuantity();
				
			// Decrement reserved quantity
			productInventory.setReservedQuantity(updatedReservedQuantity);
			inventoryRepository.save(productInventory);
			reservationRepository.save(reservation);
		}
		log.info("Found {} expired reservations", productReservation.size());
	}
 
	@Transactional
	public void consume(long orderId) {
		List<ProductReservation> reservedIProducts = reservationRepository.findReservedProductsForOrder(orderId);
		
		if(reservedIProducts.isEmpty()) {
			// check if reservedProduct is already in Consumed state
			List<ProductReservation> consumed = reservationRepository.findConsumedProductsForOrder(orderId);
			if(consumed.isEmpty()) {
				log.warn("No consumed products for orderId={}" + orderId);
				throw new OrderNotFoundException("No reserved products for order id: " + orderId);
			}
			log.info("Status is already in CONSUMED status for {} prodcuts", consumed.size());
			return;
		}
		
		log.info("Changing status to CONSUMED for {} prodcuts", reservedIProducts.size());
		for(ProductReservation reservedProduct : reservedIProducts) {
			reservedProduct.setStatus(RESERVATION_CONSUMED);
			ProductInventory productInventory = reservedProduct.getProductInventory();
			 
			int reservedQuantity = productInventory.getReservedQuantity();
			log.debug("reservedQuantity before consuming requested quantity={}", reservedQuantity);
			int requestedQuantity = reservedProduct.getQuantity();
			log.debug("requestedQuantity={}", requestedQuantity);
			reservedQuantity = reservedQuantity - requestedQuantity;
			log.debug("reservedQuantity after consuming requested quantity={}", reservedQuantity);
			
			int availableQuantity = productInventory.getAvailableQuantity();
			log.debug("Total available items before subtracting requested quantity={}", availableQuantity);
			availableQuantity = availableQuantity - requestedQuantity;
			log.debug("Total available items after subtracting requested quantity={}", availableQuantity);
			
			productInventory.setReservedQuantity(reservedQuantity);
			productInventory.setAvailableQuantity(availableQuantity);

			reservationRepository.save(reservedProduct);
			inventoryRepository.save(productInventory);
		}
		log.info("Finished changing status to CONSUMED for {} prodcuts", reservedIProducts.size());
	}
}
