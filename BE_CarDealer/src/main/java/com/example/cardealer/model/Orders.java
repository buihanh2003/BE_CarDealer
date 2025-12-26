package com.example.cardealer.model;


import com.example.cardealer.enums.OrderStatus;
import com.example.cardealer.enums.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Orders extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @ToString.Exclude
    @JsonIgnore
    private Account account;

    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;
    @OneToMany(mappedBy = "order")
    @ToString.Exclude
    @JsonIgnore
    private List<OrderItem> orderItems;
    private LocalDateTime paidAt;
    private LocalDateTime approvedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime scheduleAt;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String remark;
    private String uuid;
    @OneToOne
    @JoinColumn(name = "car_image_id")
    private CarImage carImage;
}
