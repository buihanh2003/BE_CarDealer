package com.example.cardealer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StatisticsDTO {
    private long totalOrdersCompleted;
    private BigDecimal totalOrdersPaid;
    private int totalOrderItemPaid;
    List<StatisticsOrderItemDTO> statisticsOrderItemDTOS;
}
