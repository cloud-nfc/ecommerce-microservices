package com.github.cloud_nfc.order_service_v2.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.github.cloud_nfc.order_service_v2.client.inventory.InventoryClient;
import com.github.cloud_nfc.order_service_v2.dto.OrderItemResponse;
import com.github.cloud_nfc.order_service_v2.dto.OrderRequest;
import com.github.cloud_nfc.order_service_v2.dto.OrderResponse;
import com.github.cloud_nfc.order_service_v2.dto.payment.PaymentRequest;
import com.github.cloud_nfc.order_service_v2.dto.payment.PaymentResponse;
import com.github.cloud_nfc.order_service_v2.entity.Order;
import com.github.cloud_nfc.order_service_v2.entity.OrderItem;
import com.github.cloud_nfc.order_service_v2.event.OrderPlacedEvent;
import com.github.cloud_nfc.order_service_v2.exception.OrderNotFoundException;
import com.github.cloud_nfc.order_service_v2.exception.OrderProcessingException;
import com.github.cloud_nfc.order_service_v2.exception.OrderTemporarilyUnavailableException;
import com.github.cloud_nfc.order_service_v2.exception.PaymentRetryableException;
import com.github.cloud_nfc.order_service_v2.exception.PaymentServiceException;
import com.github.cloud_nfc.order_service_v2.repository.OrderRepository;

@Service
public class OrderService {
	
	private final OrderRepository orderRepository;
	private final OrderPersistenceService orderPersistenceService;
	private final PaymentProcessingService paymentProcessingService;
	private final InventoryClient inventoryClient;
	private final KafkaTemplate<Long, OrderPlacedEvent> kafkaTemplate;	
	private final Logger log = LoggerFactory.getLogger(OrderService.class);
	
	@Autowired
	public OrderService(OrderRepository orderRepository, OrderPersistenceService orderPersistenceService, PaymentProcessingService paymentProcessingService, InventoryClient inventoryClient, KafkaTemplate kafkaTemplate) {
		this.orderRepository = orderRepository;
		this.orderPersistenceService = orderPersistenceService;
		this.paymentProcessingService = paymentProcessingService;
		this.inventoryClient = inventoryClient;
		this.kafkaTemplate = kafkaTemplate;
	}
	
	public OrderResponse processOrder(OrderRequest orderRequest) {
		
		// 1. Create Order & reserve Stock
		Order savedOrder = orderPersistenceService.createOrderAndReserveStock(orderRequest);
		
		// 2. Process Payment for this order
		PaymentRequest paymentRequest = new PaymentRequest(
			savedOrder.getId(),
			savedOrder.getTotalAmount(),
			orderRequest.getCardToken(),
			"auth-" + savedOrder.getId()
		);
						
		try {
			PaymentResponse paymentResponse = paymentProcessingService.processPayment(paymentRequest);
			
		    if ("DECLINED".equals(paymentResponse.getStatus())) {
		    	log.debug("Payment Declined due to {}", paymentResponse.getFailureReason());
		    	orderPersistenceService.updateOrderStatus(savedOrder, "PAYMENT_DECLINED");
		    	throw new OrderProcessingException(paymentResponse.getFailureReason());
		    }
		    else {	
		    	log.info("Payment Confirmed");

		    	// consume order reservations
				inventoryClient.consumeReservation(savedOrder.getId());

				orderPersistenceService.updateOrderStatus(savedOrder, "CONFIRMED");
		    }
		}
		catch (PaymentRetryableException ex) {
			log.debug("Payment did not go through - {}", ex.getMessage());
			orderPersistenceService.updateOrderStatus(savedOrder, "PAYMENT_PENDING");
			throw new OrderTemporarilyUnavailableException("Payment service temporarily unavailable");
		}
		catch (PaymentServiceException ex) {
			log.debug("Payment did not go through - {}", ex.getMessage());
			orderPersistenceService.updateOrderStatus(savedOrder, "PAYMENT_FAILED");
			throw new OrderProcessingException("Payment processing failed");
		}
		catch (OrderNotFoundException ex) {
			log.warn("Payment was successful but reservation was not consumed - {}", ex.getMessage());
			log.warn("Investigate why there were no reserved items for oder {}", savedOrder.getId());
			orderPersistenceService.updateOrderStatus(savedOrder, "CONFIRMED");
		}
		catch (feign.RetryableException ex) {
			log.error("Payment service unavailable");
			orderPersistenceService.updateOrderStatus(savedOrder, "PAYMENT_PENDING");
			throw new OrderTemporarilyUnavailableException("Payment service temporarily unavailable");
		}	
		catch (feign.FeignException ex) {
			log.error("Payment service error {}", ex.status());
			orderPersistenceService.updateOrderStatus(savedOrder, "PAYMENT_PENDING");
			throw new OrderTemporarilyUnavailableException("Payment service error");
		}
		
		// Send the message to Kafka Topic
		OrderPlacedEvent orderPlacedEvent = new OrderPlacedEvent(savedOrder.getId(), savedOrder.getEmail());
		log.info("Start - sending OrderPlacedEvent to Kafka Topic {}", orderPlacedEvent);
		kafkaTemplate.send("order-placed", orderPlacedEvent.getOrderId(), orderPlacedEvent);
		log.info("End - message sent to Kafka Topic");
		
		OrderResponse orderResponse = mapToOrderResponse(savedOrder);
		return orderResponse;
	}
	
	public OrderResponse findOrderById(Long orderId) {
		Optional<Order> order = orderRepository.findById(orderId);
		if(order.isEmpty()) {
			throw new OrderNotFoundException("Order id " + orderId + " not found");
		}

		OrderResponse orderResponse = mapToOrderResponse(order.get());
		return orderResponse;
		
	}
	
	public OrderResponse updateOrder(OrderRequest orderRequest, Long orderId) {
		Optional<Order> order = orderRepository.findById(orderId);
		if(order.isEmpty()) {
			throw new OrderNotFoundException("Order id " + orderId + " not found");
		}

		log.info("Updating order for customerId={}", orderRequest.getCustomerId());
		log.info("Validating inventory for {} items", orderRequest.getItemList().size());
		
		orderPersistenceService.reserveStock(orderRequest, orderId);
		
		//if inventory-service detects insufficient stock it throws InsufficientStockException (status code 409)
		// this gets intercepted by InventoryErrorDecoder and throws the same exception so that order-service can handle it.
	
		log.info("All items in stock. Proceeding to updating order.");

		//clear old order items
		order.get().getOrderItems().clear();
		
		// populate orderItems with new updated order items
		List<OrderItem> updatedItems = orderRequest.getItemList().stream()
				.map(x -> new OrderItem(
							x.getProductId(),
							x.getProductName(),
							x.getProductPrice(),
							x.getQuantity(),
							x.getProductPrice().multiply(BigDecimal.valueOf(x.getQuantity()))
						)
					)
				.collect(Collectors.toList());
		
		// add updated items to order
		order.get().addItems(updatedItems);
		
		// save order to db
		Order updatedOrder = orderRepository.save(order.get());
		
		// map updatedOrder to OrderResponse;
		return mapToOrderResponse(updatedOrder);
	}
	
	public void deleteOrder(Long orderId) {
		Optional<Order> order = orderRepository.findById(orderId);
		if(order.isEmpty()) {
			throw new OrderNotFoundException("Order id " + orderId + " not found");
		}
		orderRepository.delete(order.get());
	}

	private OrderResponse mapToOrderResponse(Order order) {
		OrderResponse orderResponse = new OrderResponse();
		orderResponse.setOrderId(order.getId());
		orderResponse.setCustomerId(order.getCustomerId());
		orderResponse.setCreateDate(order.getCreateDate());
		orderResponse.setTotalAmount(order.getTotalAmount());
		
		List<OrderItemResponse> orderItemsResponse = order.getOrderItems().stream()
														.map(x -> new OrderItemResponse(
															x.getProductId(),
															x.getProductName(),
															x.getProductPrice(),
															x.getQuantity(),
															x.getSubTotal()))
														.collect(Collectors.toList());
		orderResponse.setItems(orderItemsResponse);
		return orderResponse;
	}

}
