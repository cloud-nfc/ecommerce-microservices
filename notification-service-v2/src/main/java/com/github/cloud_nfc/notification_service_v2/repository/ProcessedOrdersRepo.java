package com.github.cloud_nfc.notification_service_v2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.github.cloud_nfc.notification_service_v2.entity.ProcessedOrders;

@Repository
public interface ProcessedOrdersRepo extends JpaRepository<ProcessedOrders, Long>{

}
