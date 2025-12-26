package com.example.cardealer.service;

import com.example.cardealer.enums.OrderStatus;
import com.example.cardealer.model.Account;
import com.example.cardealer.model.CartItem;
import com.example.cardealer.model.Orders;
import com.example.cardealer.model.dto.MonthlyRevenueDTO;
import com.example.cardealer.repository.BaseRepository;

import java.util.List;

public interface OrdersService extends BaseService<Orders, Long> {
    Orders createOrder(Long accountId, List<CartItem> cartItems);
    List<Orders> getOrdersByAccount(Long accountId);
    Orders getOrderByUuid(String uuid);
    long countByOrderStatus(OrderStatus orderStatus);
    List<Orders> findAllByOrderStatusOrders(OrderStatus orderStatus);
    List<MonthlyRevenueDTO> getMonthlyTotalAmountDto(int year, OrderStatus orderStatus);
    List<Orders> findByAccountIn(List<Account> keyword);
    List<Orders> findAllByFullname(String keyword);
}
