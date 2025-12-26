package com.example.cardealer.repository;


import com.example.cardealer.enums.OrderStatus;
import com.example.cardealer.model.Account;
import com.example.cardealer.model.Orders;
import com.example.cardealer.model.dto.MonthlyRevenueDTO;
import feign.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrdersRepository extends BaseRepository<Orders, Long> {
    List<Orders> findByAccountId(Long accountId);
    Orders findByUuid(String uuid);
    long countByOrderStatus(OrderStatus orderStatus);
    List<Orders> findAllByOrderStatus(OrderStatus orderStatus);

    @Query("SELECT new com.example.cardealer.model.dto.MonthlyRevenueDTO(MONTH(o.createdTime), SUM(o.totalAmount)) " +
            "FROM Orders o " +
            "WHERE YEAR(o.createdTime) = :year AND o.orderStatus = :status " +
            "GROUP BY MONTH(o.createdTime) " +
            "ORDER BY MONTH(o.createdTime)")
    List<MonthlyRevenueDTO> getMonthlyTotalAmountDto(@Param("year") int year, @Param("status") OrderStatus status);
    List<Orders> findByAccountIn(List<Account> keyword);
    @Query(value = "SELECT o.* " +
            "FROM orders o " +
            "INNER JOIN account a ON o.account_id = a.id " +
            "INNER JOIN user_profile u ON a.user_profile_id = u.id " +
            "WHERE u.full_name LIKE CONCAT('%', :keyword, '%')", nativeQuery = true)
    List<Orders> findAllByFullname(@Param("keyword") String keyword);
}

