package com.example.cardealer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CarResponseSaveDTO {
    public String name;
    private String description;
    private BigDecimal price;
    private int stock;
    private Long carTypeId;
}
