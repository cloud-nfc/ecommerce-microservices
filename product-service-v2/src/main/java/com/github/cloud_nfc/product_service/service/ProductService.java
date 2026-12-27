package com.github.cloud_nfc.product_service.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.github.cloud_nfc.product_service.dto.ProductRequest;
import com.github.cloud_nfc.product_service.dto.ProductResponse;
import com.github.cloud_nfc.product_service.entity.Product;
import com.github.cloud_nfc.product_service.exception.ProductNotFoundException;
import com.github.cloud_nfc.product_service.repository.ProductRepository;

@Service
public class ProductService {
	
	private Logger logger = LoggerFactory.getLogger(ProductService.class);
	private ProductRepository productRepository;
	
	@Autowired
	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public ProductResponse findProductById(String id) {
		ProductResponse response = null;
		Optional<Product> product = productRepository.findById(id);
		
		if(product.isEmpty()) {
			throw new ProductNotFoundException("Prodict with id " + id + " not found");
		}

		response = new ProductResponse(
					product.get().getId(), 
					product.get().getName(), 
					product.get().getDescription(),
					product.get().getPrice());
		return response;
	}
	
	public List<ProductResponse> findAll() {
		
		List<Product> products = productRepository.findAll();

		// we could instead use a mapper to map entity into dto
		List<ProductResponse> responses = products.stream()
				.map(product -> new ProductResponse(product.getId(), product.getName(),
				product.getDescription(), product.getPrice()))
				.collect(Collectors.toList());
		return responses;
	}
	
	public ProductResponse createProduct(ProductRequest productRequest) {
		Product productToSave = new Product(productRequest.getName(), productRequest.getDescription(), productRequest.getPrice());
		Product savedProduct = productRepository.save(productToSave); //Spring MOngoJpa will throw exception if data is not saved.  We're catching this error in the global exception handler
		
		// INFO log after successful save
	    logger.info("Product saved successfully: id={}, name={}", savedProduct.getId(), savedProduct.getName());
		
	    return new ProductResponse(savedProduct.getId(), savedProduct.getName(), savedProduct.getDescription(), savedProduct.getPrice());
	}
}
