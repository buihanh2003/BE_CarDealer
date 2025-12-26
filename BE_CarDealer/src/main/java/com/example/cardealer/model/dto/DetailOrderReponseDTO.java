package com.example.cardealer.model.dto;

import com.example.cardealer.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DetailOrderReponseDTO {
    private String uuid;
    private String customerName;
    private String phoneNumber;
    private String email;
    private LocalDateTime orderDate;
    private LocalDateTime schedule;
    List<OrderItemDetailResponseDTO> orderItemDetails;
    private OrderStatus orderStatus;
    private BigDecimal totalAmount;
    private String remarks;
}
