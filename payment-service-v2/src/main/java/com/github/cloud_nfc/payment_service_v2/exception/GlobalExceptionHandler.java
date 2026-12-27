package com.github.cloud_nfc.payment_service_v2.exception;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	private Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler
    public ResponseEntity<MarqetaProcessingExceptionErrorResponse> handleMarqetaProcessingException(MarqetaProcessingException ex) {

	    HttpStatus status = ex.isRetryable()
	            ? HttpStatus.SERVICE_UNAVAILABLE
	            : HttpStatus.INTERNAL_SERVER_ERROR;

	    String errorCode = ex.isRetryable()
	            ? "PAYMENT_RETRYABLE"
	            : "PAYMENT_PROVIDER_ERROR";
	    
    		MarqetaProcessingExceptionErrorResponse errorResponse = new MarqetaProcessingExceptionErrorResponse();
    		errorResponse.setHttpStatusCode(status.value());
    		errorResponse.setMsg(ex.getMessage());
    		errorResponse.setRetryable(ex.isRetryable());
    		errorResponse.setErrorCode(errorCode);
    		errorResponse.setTimestamp(Instant.now());
    		
    		return ResponseEntity.status(status).body(errorResponse);
    }


    /**
     * Safety net — uncaught exceptions
     * Should be rare
     * We wrapped 5xx errors in ErrorDecoder inside MarqetaProcessingException. These get handled by the handler above
     * The handler below handles 5xx errors that are thrown by other parts of the application: Ex: Local bugs, Infrastructure failures before feign, etc.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<MarqetaProcessingExceptionErrorResponse> handleGenericException(Exception ex) {
        logger.error("Unexpected system error in PaymentService", ex);

        MarqetaProcessingExceptionErrorResponse error =
                new MarqetaProcessingExceptionErrorResponse();

        error.setTimestamp(Instant.now());
        error.setHttpStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.setErrorCode("PAYMENT_INTERNAL_ERROR");
        error.setMsg("An unexpected internal error occurred");
        error.setRetryable(false);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
