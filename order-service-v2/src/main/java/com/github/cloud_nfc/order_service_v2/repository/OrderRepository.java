package com.github.cloud_nfc.order_service_v2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.cloud_nfc.order_service_v2.entity.Order;

public interface OrderRepository extends JpaRepository <Order, Long> {

}
