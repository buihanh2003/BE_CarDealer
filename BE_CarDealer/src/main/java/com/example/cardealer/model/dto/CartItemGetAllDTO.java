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
public class CartItemGetAllDTO {
    private Long id;
    private String carName;
    private BigDecimal price;
    private int quantity;
    private BigDecimal totalAmount;
    private String updatedDate;
    private String imageUrl;
}
