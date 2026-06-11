package com.api.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.ZonedDateTime;

public class MarketplaceStockRestoredEvent extends EventType {
    String marketplace;
    String externalOrderId;
    Integer quantity;

    public MarketplaceStockRestoredEvent(
            @NotBlank String eventId,
            @NotBlank String type,
            @NotNull ZonedDateTime occurredAt,
            String marketplace,
            @NotBlank String accountId,
            String externalOrderId,
            @NotBlank String sku,
            @PositiveOrZero Integer quantity
    ) {
        this.eventId = eventId;
        this.type = type;
        this.occurredAt = occurredAt;
        this.marketplace = marketplace;
        this.accountId = accountId;
        this.externalOrderId = externalOrderId;
        this.sku = sku;
        this.quantity = quantity;
    }
}