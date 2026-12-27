package com.github.cloud_nfc.order_service_v2.client.inventory;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.github.cloud_nfc.order_service_v2.config.feign.InventoryFeignConfig;
import com.github.cloud_nfc.order_service_v2.dto.inventory.InventoryRequest;
import com.github.cloud_nfc.order_service_v2.dto.inventory.InventoryResponse;


@FeignClient(
		value="inventory-service-v2", 
		// url = "${inventory.service.url}", // we're using Eureka Naming service for service discovery.  No need to hardcode url.
		configuration = InventoryFeignConfig.class //Update Feign Client to use InventoryFeighConfig.java
)
public interface InventoryClient {
	@PostMapping("/api/inventory")
	InventoryResponse reserveStock(@RequestBody List<InventoryRequest> inventoryRequest);
	
	@PostMapping("/api/inventory/consume/{orderId}")
	ResponseEntity<Void> consumeReservation(@PathVariable long orderId);
}
