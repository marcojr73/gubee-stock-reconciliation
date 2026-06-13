package com.api.domain.model;

import com.api.domain.exception.StockHistoryNotFoundException;
import com.api.domain.exception.StockNotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class StockHistory {
    private UUID id;

    private String eventId;

    private String accountId;

    private String sku;

    private Integer quantity;

    private String reason;

    private String externalOrderId;

    private LocalDateTime createdAt;

    public StockHistory(
            UUID id,
            String eventId,
            String accountId,
            String sku,
            Integer quantity,
            String reason,
            String externalOrderId,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.eventId = eventId;
        this.accountId = accountId;
        this.sku = sku;
        this.quantity = quantity;
        this.reason = reason;
        this.externalOrderId = externalOrderId;
        this.createdAt = createdAt;
    }

    public static void validateOrderHasBeenCreated(
            List<StockHistory> stockHistory,
            String externalOrderId
    ) {
        boolean hasOrderCreated = stockHistory.stream()
                .anyMatch(history ->
                        history.getReason().equals("ORDER_CREATED") && history.getExternalOrderId().equals(externalOrderId)
                );

        if(hasOrderCreated) {
            throw new StockHistoryNotFoundException(
                    "Não foi encontrada uma ordem de compra para o SKU e externalOrderId: " + externalOrderId
            );
        }
    }

    public UUID getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getSku() {
        return sku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }

    public String getExternalOrderId() {
        return externalOrderId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public void setExternalOrderId(String externalOrderId) {
        this.externalOrderId = externalOrderId;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
