package com.example.cardealer.repository;

import com.example.cardealer.model.Payment;

import java.util.Optional;

public interface PaymentRepository extends BaseRepository<Payment, Long>{
    Optional<Payment> findByTransactionId(String transactionId);
    Optional<Payment> findByOrdersId(long orderId);
}
