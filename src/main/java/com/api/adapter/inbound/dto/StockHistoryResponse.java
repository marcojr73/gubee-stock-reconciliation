package com.api.adapter.inbound.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockHistoryResponse {
    private String eventType;
    private Integer quantityBefore;
    private Integer quantityAfter;
    private LocalDateTime occurredAt;
}
