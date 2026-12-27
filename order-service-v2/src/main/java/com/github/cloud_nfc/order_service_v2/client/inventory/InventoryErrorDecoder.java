package com.github.cloud_nfc.order_service_v2.client.inventory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.cloud_nfc.order_service_v2.exception.InsufficientStockException;
import com.github.cloud_nfc.order_service_v2.exception.InventoryErrorResponse;
import com.github.cloud_nfc.order_service_v2.exception.OrderNotFoundException;
import com.github.cloud_nfc.order_service_v2.exception.ProductNotFoundException;

import feign.FeignException;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;

public class InventoryErrorDecoder implements ErrorDecoder  {

    private final ObjectMapper mapper;
    private static final Logger log = LoggerFactory.getLogger(InventoryErrorDecoder.class);

    private final ErrorDecoder defaultDecoder = new Default();
    
    @Autowired
    public InventoryErrorDecoder(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Exception decode(String methodKey, Response response) {

        int status = response.status();

        if (response.body() == null) {
            return defaultDecoder.decode(methodKey, response);
        }

        try {
            String body = Util.toString(response.body().asReader(StandardCharsets.UTF_8));

            InventoryErrorResponse error =
                    mapper.readValue(body, InventoryErrorResponse.class);

            log.warn("InventoryService error received: status={}, errorCode={}, message={}",
                    status,
                    error.getErrorCode(),
                    error.getMsg());

            String errorCode = error.getErrorCode();

            if (errorCode == null) {
                return defaultDecoder.decode(methodKey, response);
            }

            switch (errorCode) {

                case "PRODUCT_NOT_FOUND":
                	log.debug("PRODUCT_NOT_FOUND");
                    return new ProductNotFoundException(error.getDetails());

                case "INSUFFICENT_STOCK_QUANTITIES":
                	log.debug("INSUFFICENT_STOCK_QUANTITIES");
                    return new InsufficientStockException(error.getDetails());

                case "ORDER_NOT_FOUND":
                	log.debug("ORDER_NOT_FOUND");
                    return new OrderNotFoundException(error.getMsg());

                default:
                    log.error("Unknown errorCode from InventoryService: {}", errorCode);
                    return new RuntimeException("Unknown inventory error: " + error.getMsg());
            }

        } catch (IOException ex) {
            log.error("Failed to parse InventoryService error response", ex);
            return FeignException.errorStatus(methodKey, response);
        }
    }

}