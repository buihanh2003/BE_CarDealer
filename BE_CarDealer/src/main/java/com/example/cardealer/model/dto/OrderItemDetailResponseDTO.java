package com.example.cardealer.model.dto;

import com.example.cardealer.model.CarImage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OrderItemDetailResponseDTO {
    private String name;
    private int quantity;
    private CarImage carImage;
}
