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
public class StockResponse {
    private String accountId;
    private String sku;
    private Integer quantity;
    private LocalDateTime lastUpdatedAt;
}
