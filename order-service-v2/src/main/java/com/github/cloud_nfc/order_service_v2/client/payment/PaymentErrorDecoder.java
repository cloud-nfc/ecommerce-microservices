																													package com.github.cloud_nfc.order_service_v2.client.payment;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.cloud_nfc.order_service_v2.exception.PaymentErrorResponse;
import com.github.cloud_nfc.order_service_v2.exception.PaymentRetryableException;
import com.github.cloud_nfc.order_service_v2.exception.PaymentServiceException;

import feign.FeignException;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;

public class PaymentErrorDecoder implements ErrorDecoder  {

    private final ObjectMapper mapper;
    private static final Logger log = LoggerFactory.getLogger(PaymentErrorDecoder.class);

    private final ErrorDecoder defaultDecoder = new Default();
    
    @Autowired
    public PaymentErrorDecoder(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Exception decode(String methodKey, Response response) {

        if (response.body() == null) {
            return defaultDecoder.decode(methodKey, response);
        }

        try {
            String body = Util.toString(
                    response.body().asReader(StandardCharsets.UTF_8));

            PaymentErrorResponse error =
                    mapper.readValue(body, PaymentErrorResponse.class);

            log.warn("Payment service infrastructure error: status={}, retryable={}",
                    error.getHttpStatusCode(),
                    error.isRetryable());

            if (error.isRetryable()) {
                return new PaymentRetryableException(
                        error.getMsg()
                );
            }

            return new PaymentServiceException(error.getMsg());

        } catch (IOException ex) {
            log.error("Failed to parse Payment service error", ex);
            return FeignException.errorStatus(methodKey, response);
        }
    }

}