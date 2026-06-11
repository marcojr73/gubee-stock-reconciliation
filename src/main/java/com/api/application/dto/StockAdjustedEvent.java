package com.api.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.ZonedDateTime;

public class StockAdjustedEvent extends EventType {
    Integer available;
    String reason;

    public StockAdjustedEvent(
            @NotBlank String eventId,
            @NotBlank String type,
            @NotNull ZonedDateTime occurredAt,
            @NotBlank String accountId,
            @NotBlank String sku,
            @PositiveOrZero Integer available,
            String reason
    ) {
        this.eventId = eventId;
        this.type = type;
        this.occurredAt = occurredAt;
        this.accountId = accountId;
        this.sku = sku;
        this.available = available;
        this.reason = reason;
    }
}
