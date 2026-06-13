package com.api.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class StockSyncEvent extends EventType {
    String marketplace;
    Integer quantitySent;

    public StockSyncEvent(
            @NotBlank String eventId,
            @NotBlank String type,
            @NotNull LocalDateTime occurredAt,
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
