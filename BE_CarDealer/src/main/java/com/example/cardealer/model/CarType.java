package com.example.cardealer.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class CarType extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "view_count")
    private Long viewCount;

    private String name;
    @Column(columnDefinition = "NVARCHAR(MAX)")

    @OneToMany(mappedBy = "carType")
    private List<Car> cars;

    @Column(columnDefinition = "BIT DEFAULT 0")
    private boolean deleteFlag = false;

}
