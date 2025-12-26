package com.example.cardealer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetAllScheduleResponseDTO {
    private String uuid;
    private String customerName;
    private LocalDateTime schedule;
}
