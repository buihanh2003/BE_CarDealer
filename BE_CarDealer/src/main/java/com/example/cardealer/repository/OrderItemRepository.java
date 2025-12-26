package com.example.cardealer.repository;

import com.example.cardealer.model.OrderItem;

import java.util.List;

public interface OrderItemRepository extends BaseRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);
}
