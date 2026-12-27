package com.github.cloud_nfc.product_service.exception;

import java.time.Instant;

import org.apache.logging.log4j.CloseableThreadContext.Instance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;


@ControllerAdvice
public class ProductExceptionHandler {

	private Logger log = LoggerFactory.getLogger(ProductExceptionHandler.class);
	
	// Add an exception handler using @ExceptionHandler
	@ExceptionHandler
	public ResponseEntity<ProductErrorResponse> handlerException(ProductNotFoundException exc) {
		//create a ProductErrorResponse
		ProductErrorResponse error  = new ProductErrorResponse();
		error.setHttpStatusCode(HttpStatus.NOT_FOUND.value());
		error.setMsg(exc.getMessage());
		error.setTimestamp(Instant.now());
		
		log.warn("Order not found: {}", exc.getMessage());
		
		//return a ResponseEntity
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
	}
	
	// Handles exceptions thrown by Spring Mongo Data Jpa
	@ExceptionHandler
	public ResponseEntity<ProductErrorResponse> handleDatabaseErrors(
	        DataAccessException ex, HttpServletRequest request) {

		// Log full stack trace for internal debugging
		log.error("Database error occurred while processing request to {}: ", request.getRequestURI(), ex);

		// return message error to client
		ProductErrorResponse error  = new ProductErrorResponse(
				Instant.now(),
	            "An error occurred while saving the product",
	            HttpStatus.INTERNAL_SERVER_ERROR.value());

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
	}
}
