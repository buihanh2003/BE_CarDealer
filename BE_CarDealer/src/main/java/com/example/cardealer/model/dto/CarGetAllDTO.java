package com.example.cardealer.model.dto;

import com.example.cardealer.model.CarImage;
import com.example.cardealer.model.CarType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CarGetAllDTO {

    private Long id;

    private String name;
    private String description;
    private BigDecimal price;
    private int stock;
    private int viewCount;
    private Long carTypeId;
    private String carTypeName;
    private List<String> carImagesUrl;
}
