package com.example.cardealer.repository;

import com.example.cardealer.model.CartItem;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends BaseRepository<CartItem, Long>{
    Optional<CartItem> findByCarIdAndAccountId(Long carId, Long accountId);
    List<CartItem> findByAccountId(Long accountId);
    void deleteByAccountId(Long accountId);
}
