package com.github.cloud_nfc.payment_service_v2.client.marqeta;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.cloud_nfc.payment_service_v2.dto.MarqetaAuthResponse;
import com.github.cloud_nfc.payment_service_v2.exception.MarqetaProcessingException;

import feign.Response;
import feign.codec.ErrorDecoder;

public class MarqetaErrorDecoder implements ErrorDecoder {

    private final ObjectMapper mapper;
    private static final Logger log = LoggerFactory.getLogger(MarqetaErrorDecoder.class);

    private final ErrorDecoder defaultDecoder = new Default();
    
    @Autowired
    public MarqetaErrorDecoder(ObjectMapper mapper) {
        this.mapper = mapper;
    }
    
    @Override
    public Exception decode(String methodKey, Response response) {

        byte[] bodyBytes = new byte[0];
        MarqetaAuthResponse payload = null;

        try {
            if (response.body() != null) {
    	    	// Parse JSON and map it
            	bodyBytes = response.body().asInputStream().readAllBytes();
            	payload = mapper.readValue(bodyBytes, MarqetaAuthResponse.class);
            }
        } catch (IOException ex) {
            log.error("Failed to parse Marqeta error response body", ex);
        }
        
        int status = response.status();

        String code = payload.getTransaction() != null ? payload.getTransaction().getResponse().getCode() : null;
    	String transactionState = payload.getTransaction() != null ? payload.getTransaction().getState() : null;
    	String memo = payload.getTransaction() != null ? payload.getTransaction().getResponse().getCode() : null;
    	String transactionToken = payload.getTransaction() != null ? payload.getTransaction().getToken() : null;
        
        /*
         * 409 — Idempotency / conflict
         * IMPORTANT: NOT retryable, NOT declined
         */
        if (status == 409) {
            return new MarqetaProcessingException(
                    "Marqeta idempotency conflict",
                    409,
                    false,      // declined
                    false,      // retryable
                    transactionState,
                    memo,
                    code,
                    transactionToken
            );
        }
	
        /*
         * 402 — Card declined (terminal)
         */
        else if (status == 402) {
            return new MarqetaProcessingException(
            		"Payment declined by issuer",
                    402,
                    true,       // declined
                    false,      // retryable
                    transactionState,
                    memo,
	                code,
	                transactionToken
	        );
	    }
	
        /*
         * 429 (Too Many Requests) — Rate limited (retryable)
         */
        else if (status == 429) {
            return new MarqetaProcessingException(
            		"Marqeta rate limit exceeded",
            		429,
            		false,		// declined
	                true,       // retryable
                    transactionState,
                    memo,
                    code,
                    transactionToken
	         );
	    }
        	
	    /*
	     * 5xx — Marqeta infrastructure failure (retryable)
	    */
        if (status >= 500) {
            return new MarqetaProcessingException(
                    "Marqeta server error",
                    status,
                    false,		// declined
                    true,       // retryable
                    transactionState,
                    memo,
                    code,
                    transactionToken
            );
        }
	
        /*
         * Anything else — unknown, non-retryable safety net
         */
        return new MarqetaProcessingException(
                "Unexpected Marqeta error",
                status,
                false,
                false,
                transactionState,
                memo,
                code,
                transactionToken
        );
    }
}
