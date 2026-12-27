package com.github.cloud_nfc.product_service.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.github.cloud_nfc.product_service.entity.Product;

public interface ProductRepository extends MongoRepository<Product, String> {
}