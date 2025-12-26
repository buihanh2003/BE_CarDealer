package com.example.cardealer.model;

import com.example.cardealer.enums.DeleteFlag;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Car extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;
    private BigDecimal price;
    private int stock;
    private int viewCount;
    @Column(columnDefinition = "BIT DEFAULT 0")
    private boolean isDeleted = false;
    @ManyToOne(fetch = FetchType.LAZY)
    private CarType carType;

    @OneToMany(mappedBy = "car")
    private List<CarImage> carImages;

}
