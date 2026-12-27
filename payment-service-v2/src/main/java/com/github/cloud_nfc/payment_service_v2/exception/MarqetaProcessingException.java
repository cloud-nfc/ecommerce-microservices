package com.github.cloud_nfc.payment_service_v2.exception;

public class MarqetaProcessingException extends RuntimeException {

    private final int httpStatus;
    private final boolean declined;
    private final boolean retryable;
    private final String transactionState;
    private final String memo;
    private final String responseCode;
    private final String transactionToken;

    public MarqetaProcessingException(
            String message,
            int httpStatus,
            boolean declined,
            boolean retryable,
            String transactionState,
            String memo,
            String responseCode,
            String transactionToken
    ) {
        super(message);
        this.httpStatus = httpStatus;
        this.declined = declined;
        this.retryable = retryable;
        this.transactionState = transactionState;
        this.memo = memo;
        this.responseCode = responseCode;
        this.transactionToken = transactionToken;
    }

	public int getHttpStatus() {
		return httpStatus;
	}

	public boolean isDeclined() {
		return declined;
	}

	public boolean isRetryable() {
		return retryable;
	}

	public String getTransactionState() {
		return transactionState;
	}

	public String getMemo() {
		return memo;
	}

	public String getResponseCode() {
		return responseCode;
	}

	public String getTransactionToken() {
		return transactionToken;
	}
}
