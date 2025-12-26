package com.example.cardealer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScheduleCar {
    private String orderId;
    private LocalDateTime scheduledDateTime;
    private String remark;
}
