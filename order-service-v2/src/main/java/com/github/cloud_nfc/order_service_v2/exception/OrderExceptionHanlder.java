package com.github.cloud_nfc.order_service_v2.exception;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class OrderExceptionHanlder {

	private final Logger log = LoggerFactory.getLogger(OrderExceptionHanlder.class);
	
	// Add an exception handler using @ExceptionHandler
	@ExceptionHandler
	public ResponseEntity<OrderErrorResponse> handlerException(OrderNotFoundException ex) {

		OrderErrorResponse error  = new OrderErrorResponse();
		error.setHttpStatusCode(HttpStatus.NOT_FOUND.value());
		error.setMsg(ex.getMessage());
		error.setTimestamp(Instant.now());
		error.setErrorCode("ORDER_NOT_FOUND");
		
		//return a ResponseEntity
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
	}
	
	@ExceptionHandler
	public ResponseEntity<OrderErrorResponse> handleInsufficientStock(InsufficientStockException ex) {
	    log.warn("Order rejected due to insufficient stock: {}", ex.getProducts());

	    OrderErrorResponse error = new OrderErrorResponse(
	    		Instant.now(),
	    		ex.getMessage(),	    		
	    		HttpStatus.CONFLICT.value(),
	    		"INSUFFICIENT_STOCK",
	            ex.getProducts()
	    );

	    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
	}
	
	@ExceptionHandler
	public ResponseEntity<OrderErrorResponse> handlerException(ProductNotFoundException ex) {
		log.warn("Product not found: {}", ex.getMessage());
		
	    OrderErrorResponse error = new OrderErrorResponse(
	    		Instant.now(),
	    		ex.getMessage(),	    		
	    		HttpStatus.CONFLICT.value(),
	    		"PRODUCT_NOT_FOUND",
	            ex.getProducts()
	    );		
		//return a ResponseEntity
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
	}
	
	// Handles retryable infrastructure failures (e.g. Payment service unavailable)
	@ExceptionHandler
	public ResponseEntity<OrderErrorResponse> handlerException(OrderTemporarilyUnavailableException ex) {
		log.error("Order temporarily unavailable {}", ex.getMessage());
		
		OrderErrorResponse error = new OrderErrorResponse();
		error.setTimestamp(Instant.now());
		error.setMsg("We're currently unable to complete your order. Please try again shortly");
		error.setHttpStatusCode(HttpStatus.SERVICE_UNAVAILABLE.value()); //503
		error.setErrorCode("ORDER_TEMPORARILY_UNAVAILABLE");
		error.setDetails(null); // no inventory specific details here

		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
	}
	
	// Handles non-retryable internal processing failures from payment service
	@ExceptionHandler
	public ResponseEntity<OrderErrorResponse> handlerException(OrderProcessingException ex) {
		log.error("Order processing failed {}", ex.getMessage());
		
		OrderErrorResponse error = new OrderErrorResponse();
		error.setTimestamp(Instant.now());
		error.setHttpStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value()); //500
		error.setErrorCode("ORDER_PAYMENT_FAILED");
		error.setMsg(ex.getMessage());
		error.setDetails(null);
		
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);		
	}
}
