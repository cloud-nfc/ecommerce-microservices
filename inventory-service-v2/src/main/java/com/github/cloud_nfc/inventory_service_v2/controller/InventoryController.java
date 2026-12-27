package com.github.cloud_nfc.inventory_service_v2.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.cloud_nfc.inventory_service_v2.dto.InventoryRequest;
import com.github.cloud_nfc.inventory_service_v2.dto.InventoryResponse;
import com.github.cloud_nfc.inventory_service_v2.service.InventoryService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

	private final InventoryService inventoryService;
	private Logger log = LoggerFactory.getLogger(InventoryController.class);
	
	private Environment environment;
	
	@Autowired
	public InventoryController(InventoryService inventoryService, Environment environment) {
		this.inventoryService = inventoryService;
		this.environment = environment;
	}
	
	@PostMapping
	public ResponseEntity<InventoryResponse> reserve(@RequestBody List<InventoryRequest> request) {
		log.info("Received inventory.  Validating {} items to reserve", request.size());
		InventoryResponse response = inventoryService.reserveItems(request);
		log.info("Inventory check completed: {} items reserved", response.getProducts().size());
		String port = environment.getProperty("local.server.port");
		log.info("Server port={}", port);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
	@PostMapping("/consume/{orderId}")
	public ResponseEntity<Void> consume(@PathVariable int orderId) {
		log.info("Reservation was consumed for orderId={}", orderId);
		inventoryService.consume(orderId);
		return ResponseEntity.status(HttpStatus.CREATED).body(null);
	}
}
