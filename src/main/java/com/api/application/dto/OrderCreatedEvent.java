package com.api.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class OrderCreatedEvent extends EventType {
        String marketplace;
        String externalOrderId;
        Integer quantity;

    public OrderCreatedEvent(
            @NotBlank String eventId,
            @NotBlank String type,
            @NotNull LocalDateTime occurredAt,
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