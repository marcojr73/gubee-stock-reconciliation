package com.api.adapter.inbound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventRequest {

    @NotBlank
    private String type;

    @NotBlank
    private String accountId;

    @NotBlank
    private String sku;

    private String marketplace;

    private String externalOrderId;

    @NotNull
    private LocalDateTime occurredAt;

    @PositiveOrZero
    private Integer quantity;

    @PositiveOrZero
    private Integer available;

    private String reason;

    @PositiveOrZero
    private Integer quantitySent;
}
