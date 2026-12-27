package com.github.cloud_nfc.payment_service_v2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.github.cloud_nfc.payment_service_v2.entity.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

	Optional<Payment> findByIdempotentKey(String idempotentKey);
}
