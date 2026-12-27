package com.github.cloud_nfc.payment_service_v2.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.github.cloud_nfc.payment_service_v2.client.marqeta.MarqetaClient;
import com.github.cloud_nfc.payment_service_v2.dto.CardAcceptor;
import com.github.cloud_nfc.payment_service_v2.dto.MarqetaAuthRequest;
import com.github.cloud_nfc.payment_service_v2.dto.MarqetaAuthResponse;
import com.github.cloud_nfc.payment_service_v2.dto.PaymentRequest;
import com.github.cloud_nfc.payment_service_v2.dto.PaymentResponse;
import com.github.cloud_nfc.payment_service_v2.entity.Payment;
import com.github.cloud_nfc.payment_service_v2.exception.MarqetaProcessingException;
import com.github.cloud_nfc.payment_service_v2.repository.PaymentRepository;

import jakarta.transaction.Transactional;

@Service
public class PaymentService {

	private MarqetaClient marqetaClient;
	private PaymentRepository repository;
	private Logger log = LoggerFactory.getLogger(PaymentService.class);
	private static final String PAYMENT_IN_PROGRESS = "IN_PROGRESS";
	private static final String PAYMENT_AUTHORIZED = "AUTHORIZED";
	private static final String PAYMENT_DECLINED = "DECLINED";

	
	@Autowired
	public PaymentService(MarqetaClient marqetaClient, PaymentRepository repository) {
		this.marqetaClient = marqetaClient;
		this.repository = repository;
	}
	
	
	//@Transactional
	// Required so that the records get written to the database when MarqetaProcessingException is caught
	// Without this annotation, the database rolls back whenever an exception is thrown.
	@Transactional(dontRollbackOn = MarqetaProcessingException.class)
	public PaymentResponse processPayment(PaymentRequest request) {

        log.info(
                "Processing payment request [orderId={}, idempotencyKey={}, amount={}]",
                request.getOrderId(),
                request.getIdempotencyKey(),
                request.getAmount()
            );
		
		MarqetaAuthResponse response = null;
		// Step 1 - Get or Create Payment record
		Payment payment = getOrCreatePayment(request);

		// Status can be: "IN_PROGRESS", "DENIED", "AUTHORIZED"
		// Step 2 - Guard Clause: If already finalized, exit early
        if (!PAYMENT_IN_PROGRESS.equals(payment.getPaymentStatus())) {
        	log.info(
        			"Payment already finalized [orderId={}, status={}]",
        			payment.getOrderId(),
        			payment.getPaymentStatus()
        		);
            return mapToPaymentResponse(payment);
        }
		
		try {
			// Step 3 - External authorization
			MarqetaAuthRequest marqetaRequest = new MarqetaAuthRequest();
			CardAcceptor cardAcceptor = new CardAcceptor("Merchant123", "Test Merchant", "Miami", "US");
			marqetaRequest.setCardAcceptor(cardAcceptor);
			marqetaRequest.setAmount(request.getAmount());
			marqetaRequest.setDescriptor(String.valueOf(request.getOrderId()));
			marqetaRequest.setNetwork("VISA");
			marqetaRequest.setCardToken(request.getCardToken());
			
	           log.debug(
	                   "Calling Marqeta authorization [orderId={}, idempotencyKey={}]",
	                   payment.getOrderId(),
	                   request.getIdempotencyKey()
	               );

	           response = marqetaClient.authorize(marqetaRequest, request.getIdempotencyKey());
	           
	            log.info(
	                    "Marqeta authorization response received [orderId={}, state={}, code={}]",
	                    payment.getOrderId(),
	                    response.getTransaction().getState(),
	                    response.getTransaction().getResponse().getCode()
	                );
		}
		// 4xx and 5xx status codes - Exception gets thrown by Decoder class
		catch (MarqetaProcessingException ex) {
	           log.warn(
	                   "Marqeta processing exception [orderId={}, httpStatus={}, declined={}, retryable={}, state={}, code={}]",
	                   payment.getOrderId(),
	                   ex.getHttpStatus(),
	                   ex.isDeclined(),
	                   ex.isRetryable(),
	                   ex.getTransactionState(),
	                   ex.getResponseCode()
	               );
			// 409 (Idempotency conflict) = Marqeta already has a record for this key 
			// 402 = Payment Required (Ex. Insufficient funds, card expired, CVV mismatch, etc.)
			if (ex.getHttpStatus() == 409 || ex.isDeclined()) {
				log.info("Reconciling payment from Marqeta exception [orderId={}, state={}]",
					payment.getOrderId(),
					ex.getTransactionState()
				);
				// Let's go fetch it to see if it was authorized or declined.
				updatePayment(payment, ex.getTransactionState(), ex.getTransactionToken(), ex.getResponseCode(), ex.getMemo());
				return mapToPaymentResponse(payment);
			}
			// 429 = Too many requests.  Marqeta is temporarily refusing requests due to rate limiting
			// 5xx = Marqeta Infrastructure error.  Ex. Timeout, service unavailable
			if(ex.isRetryable()) {
				log.info("Reconciling payment from Marqeta exception [orderId={}, state={}]", 
					payment.getOrderId(),
					ex.getTransactionState()
				);
	            payment.setPaymentStatus(PAYMENT_IN_PROGRESS);
				payment.setFailureReason(ex.getMessage());   
			}          
            payment.setUpdatedAt(Instant.now());
            repository.save(payment);

            // propagate → GlobalExceptionHandler (@RestControllerAdvice)
            throw ex;
		}
		updatePayment(payment, response.getTransaction().getState(), response.getTransaction().getToken(), response.getTransaction().getResponse().getCode(), response.getTransaction().getResponse().getMemo());
		return mapToPaymentResponse(payment);
	}
	
	private PaymentResponse mapToPaymentResponse(Payment payment) {
		PaymentResponse paymentResponse = new PaymentResponse();
		paymentResponse.setExternalTxnId(payment.getMarqetaTransactionId());
		paymentResponse.setOrderId(payment.getOrderId());
		paymentResponse.setStatus(payment.getPaymentStatus());
		paymentResponse.setFailureReason(payment.getFailureReason());
		
		return paymentResponse;
		
	}
	
	private Payment getOrCreatePayment(PaymentRequest req) {
        return repository.findByIdempotentKey(req.getIdempotencyKey())
                .orElseGet(() -> {
                    Payment p = new Payment();
                    p.setOrderId(req.getOrderId());
                    p.setIdempotentKey(req.getIdempotencyKey());
                    p.setAmount(req.getAmount());
        			p.setCreatedAt(Instant.now());
        			p.setUpdatedAt(Instant.now());
        			p.setPaymentStatus(PAYMENT_IN_PROGRESS);	

        			try {
        				return repository.saveAndFlush(p);
        			} //race condition.
        			catch(DataIntegrityViolationException ex) {
        	        	// Duplicate idempotency key → fetch existing record
        	        	p = repository.findByIdempotentKey(req.getIdempotencyKey()).get();
        	        	return p;
        			}
                });
    }
	
	private void updatePayment(Payment payment, String transactionStatus, String transactionToken, String code, String memo) {
		
		log.info(
			    "Payment state updated [orderId={}, newStatus={}, marqetaTxnId={}]",
			    payment.getOrderId(),
			    payment.getPaymentStatus(),
			    payment.getMarqetaTransactionId()
			);
		// 2xx status code
		// Marqeta Simulation 2.0 returns 201 even for declines
		// CHECK THE BODY FOR ACTUAL APPROVAL
		if ("CLEARED".equals(transactionStatus) || ("PENDING".equals(transactionStatus) && "0000".equals(code))) {			
			payment.setPaymentStatus(PAYMENT_AUTHORIZED);
			payment.setMarqetaTransactionId(transactionToken);
			payment.setUpdatedAt(Instant.now());		
			payment.setFailureReason(null);
			repository.save(payment);
		}
		else if("DECLINED".equals(transactionStatus)){
			payment.setPaymentStatus(PAYMENT_DECLINED);
			payment.setMarqetaTransactionId(transactionToken);
			payment.setUpdatedAt(Instant.now());		
			payment.setFailureReason(memo); // e.g. "Insufficient funds" or Card Expired
			repository.save(payment);
		}	
		else {
			// Unknown state — safest option
			payment.setPaymentStatus("FAILED");
			payment.setFailureReason("UNKNOWN_MARQETA_STATE");
			payment.setUpdatedAt(Instant.now());
			log.error(
				    "Unknown Marqeta transaction state [orderId={}, state={}, code={}]",
				    payment.getOrderId(),
				    transactionStatus,
				    code
				);
			repository.save(payment);
		}
	}
	
}
