package com.github.cloud_nfc.order_service_v2.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.cloud_nfc.order_service_v2.client.inventory.InventoryClient;
import com.github.cloud_nfc.order_service_v2.dto.OrderRequest;
import com.github.cloud_nfc.order_service_v2.dto.inventory.InventoryRequest;
import com.github.cloud_nfc.order_service_v2.dto.inventory.InventoryResponse;
import com.github.cloud_nfc.order_service_v2.entity.Order;
import com.github.cloud_nfc.order_service_v2.entity.OrderItem;
import com.github.cloud_nfc.order_service_v2.exception.OrderProcessingException;
import com.github.cloud_nfc.order_service_v2.exception.OrderTemporarilyUnavailableException;
import com.github.cloud_nfc.order_service_v2.repository.OrderRepository;

@Service
public class OrderPersistenceService {

	private final OrderRepository orderRepository;
	private final InventoryClient inventoryClient;
	private Logger log = LoggerFactory.getLogger(OrderPersistenceService.class);
	
	@Autowired
	public OrderPersistenceService(OrderRepository orderRepository, InventoryClient inventoryClient) {
		this.orderRepository = orderRepository;
		this.inventoryClient = inventoryClient;
	}
	
	@Transactional
	public Order createOrderAndReserveStock(OrderRequest orderRequest) {

	    Order order = createOrder(orderRequest);

		// if inventory-service detects insufficient stock it throws InsufficientStockException (status code 409)
		// this exception gets intercepted by InventoryErrorDecoder and throws the same exception so that OrderExceptionHandler can handle it.
	    reserveStock(orderRequest, order.getId());
	    return order;
	}
			
	public Order createOrder(OrderRequest orderRequest) {
		log.info("Creating order for customerId={}", orderRequest.getCustomerId());
		
		Order order = new Order(orderRequest.getCustomerId());
		
		List<OrderItem> orderItems = orderRequest.getItemList().stream()
				.map(x -> new OrderItem(
						x.getProductId(),
						x.getProductName(),
						x.getProductPrice(),
						x.getQuantity(),
						x.getProductPrice().multiply(BigDecimal.valueOf(x.getQuantity()))))
				.collect(Collectors.toList());
		
		order.addItems(orderItems);
		order.setEmail(orderRequest.getEmail());
		Order savedOrder = orderRepository.save(order); //doesn't commit to the db yet.  Reason I'm calling save is to retrieve the db generated id for this order
		log.info("Order created with PENDING status: orderId={}", order.getId());
		return savedOrder;
	}

	public InventoryResponse reserveStock(OrderRequest orderRequest, Long orderId) {
		log.info("Validating inventory items for customerId={}, orderId={}", orderRequest.getCustomerId(), orderId);
		log.info("Validating if items are in stock for {} items", orderRequest.getCustomerId(), orderId, orderRequest.getItemList().size());
		
		try {
			//map orderRequest -> InventoryRequest
			List<InventoryRequest> inventoryRequestList = orderRequest.getItemList().stream()
					.map(x -> new InventoryRequest(
							orderId,
							x.getProductId(),
							x.getQuantity()
							))
					.collect(Collectors.toList());
	
			//use feign to call inventoryService
			InventoryResponse stockResults = inventoryClient.reserveStock(inventoryRequestList);
			log.info("All Items are in stock");
			log.debug("Inventory service returned: {}", stockResults);
			return stockResults;
		}
		catch (feign.RetryableException ex) {
			log.error("Inventory service unavailable");
			throw new OrderTemporarilyUnavailableException("Inventory service temporarily unavailable");

		} catch (feign.FeignException ex) {
			log.error("Inventory service error {}", ex.status());
			throw new OrderProcessingException("Inventory service error");
		}
	}
	
	@Transactional
	public void updateOrderStatus(Order order, String status) {
	    order.setStatus(status);
		orderRepository.save(order); // Not necessary to perform save.  JPA detects the change and auto commits to the db - (aka Dirty Checking)
	}
}
