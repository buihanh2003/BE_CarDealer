package com.example.cardealer.model.dto;

import com.example.cardealer.model.CarImage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderGetAllDTO {
    private Long id;
    private String uuid;
    private String customerName;
    private LocalDateTime createdDateTime;
    private BigDecimal totalPrice;
    private String orderStatus;
    private String imageUrl;
}
