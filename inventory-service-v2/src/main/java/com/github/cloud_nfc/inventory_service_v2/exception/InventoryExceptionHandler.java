package com.github.cloud_nfc.inventory_service_v2.exception;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class InventoryExceptionHandler {

	private Logger logger = LoggerFactory.getLogger(InventoryExceptionHandler.class);
	
	// Add an exception handler using @ExceptionHandler
	@ExceptionHandler
	public ResponseEntity<InventoryErrorResponse> handlerException(ProductNotFoundException ex) {
		logger.info("Product not found: {}", ex.getProducts());
		
		InventoryErrorResponse error = new InventoryErrorResponse(
				Instant.now(),
				ex.getMessage(),
				HttpStatus.NOT_FOUND.value(),
				"PRODUCT_NOT_FOUND",
				ex.getProducts()		
		);		
		//return a ResponseEntity
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
	}
	
	@ExceptionHandler
	public ResponseEntity<InventoryErrorResponse> handlException(InsufficientStockException ex) {

		logger.warn("Returning 409 Insufficient Stock: {}", ex.getProducts());
		 
		InventoryErrorResponse error = new InventoryErrorResponse(
				Instant.now(),
				ex.getMessage(),
				HttpStatus.CONFLICT.value(),
				"INSUFFICENT_STOCK_QUANTITIES",
				ex.getProducts()
		);
		return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
	}
	
	@ExceptionHandler
	public ResponseEntity<InventoryErrorResponse> handlerException(OrderNotFoundException ex) {
		InventoryErrorResponse error = new InventoryErrorResponse(
			Instant.now(),
			ex.getMessage(),
			HttpStatus.NOT_FOUND.value(),
			"ORDER_NOT_FOUND",
			null
		);
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
	}
}
