package com.api.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.ZonedDateTime;

public class StockSyncSentEvent extends EventType {
    String marketplace;
    Integer quantitySent;

    public StockSyncSentEvent(
            @NotBlank String eventId,
            @NotBlank String type,
            @NotNull ZonedDateTime occurredAt,
            String marketplace,
            @NotBlank String accountId,
            @NotBlank String sku,
            @PositiveOrZero Integer quantitySent
    ) {
        this.eventId = eventId;
        this.type = type;
        this.occurredAt = occurredAt;
        this.marketplace = marketplace;
        this.accountId = accountId;
        this.sku = sku;
        this.quantitySent = quantitySent;
    }
}
