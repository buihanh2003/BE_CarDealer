package com.example.cardealer.service;

import com.example.cardealer.model.Orders;
import com.example.cardealer.model.Payment;

import java.util.Optional;

public interface PaymentService extends BaseService<Payment, Long>{
    Payment createPayment(Orders orders, String method);
    Optional<Payment> findByTransactionId(String transactionId);
    Optional<Payment> findByOrderId(long orderId);
}
