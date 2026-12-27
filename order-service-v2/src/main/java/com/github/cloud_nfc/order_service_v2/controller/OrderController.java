package com.github.cloud_nfc.order_service_v2.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.cloud_nfc.order_service_v2.dto.OrderRequest;
import com.github.cloud_nfc.order_service_v2.dto.OrderResponse;
import com.github.cloud_nfc.order_service_v2.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
	
	private final OrderService orderService;
	private Logger log = LoggerFactory.getLogger(OrderService.class);
	
	@Autowired
	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@GetMapping("/{id}")
	public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
		log.info("Received request: GET /api/orders/{}", id);
		OrderResponse orderResponse = orderService.findOrderById(id);
		return ResponseEntity.status(HttpStatus.OK).body(orderResponse);
	}
	
	@PostMapping
	public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest request) {
		log.info("Received request to create order for customerId={} with {} items",
	             request.getCustomerId(),
	             request.getItemList().size());
		OrderResponse orderResponse = orderService.processOrder(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(orderResponse);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<OrderResponse> updateOrder(@RequestBody OrderRequest request, @PathVariable Long id) {
		OrderResponse orderResponse = orderService.updateOrder(request, id);
		return ResponseEntity.status(HttpStatus.OK).body(orderResponse);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
		orderService.deleteOrder(id);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	}
	
	@GetMapping("/test")
	public String testing() {
		return "Testing";
	}
}
