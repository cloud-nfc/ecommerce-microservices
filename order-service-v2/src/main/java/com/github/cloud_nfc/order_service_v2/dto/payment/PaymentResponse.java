package com.github.cloud_nfc.order_service_v2.dto.payment;

public class PaymentResponse {

    private Long orderId;
    private String status;
    private String externalTxnId;
    private String failureReason;
	
    public PaymentResponse() {
    	
    }
    
    public Long getOrderId() {
		return orderId;
	}
	
    public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}
	
    public String getStatus() {
		return status;
	}
	
    public void setStatus(String status) {
		this.status = status;
	}
	
    public String getExternalTxnId() {
		return externalTxnId;
	}
	
    public void setExternalTxnId(String externalTxnId) {
		this.externalTxnId = externalTxnId;
	}
	
    public String getFailureReason() {
		return failureReason;
	}
	
    public void setFailureReason(String failureReason) {
		this.failureReason = failureReason;
	}
    
}
