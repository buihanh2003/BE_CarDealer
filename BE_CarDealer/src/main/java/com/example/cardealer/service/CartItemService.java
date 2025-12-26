package com.example.cardealer.service;

import com.example.cardealer.model.CartItem;

import java.util.List;

public interface CartItemService extends BaseService<CartItem, Long>{
    void addToCart(Long accountId, Long carId, int quantity);
    List<CartItem> getCartItems(Long accountId);
    void removeCartItem(Long cartItemId);
    void clearCartItems(Long accountId);
    void updateCartItem(Long cartItemId, int quantity);
}
