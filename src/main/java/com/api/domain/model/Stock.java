package com.api.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Stock {
    private UUID id;

    private String accountId;

    private String sku;

    private String marketplace;

    private Integer quantity;

    private Long version;

    private LocalDateTime lastUpdatedAt;

    private LocalDateTime createdAt;

    public Stock() {}

    public Stock(
            UUID id,
            String accountId,
            String sku,
            String marketplace,
            Integer quantity,
            Long version,
            LocalDateTime lastUpdatedAt,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.accountId = accountId;
        this.sku = sku;
        this.marketplace = marketplace;
        this.quantity = quantity;
        this.version = version;
        this.lastUpdatedAt = lastUpdatedAt;
        this.createdAt = createdAt;
    }

    public void adjustQuantity(Integer newQuantity) {
        this.quantity = newQuantity;
        this.updateTimestamp();
    }

    public void decreaseQuantity(Integer amount) {
        if (this.quantity < amount) {
            throw new IllegalStateException("Estoque insuficiente para a operação");
        }
        this.quantity -= amount;
        this.updateTimestamp();
    }

    public void increaseQuantity(Integer amount) {
        this.quantity += amount;
        this.updateTimestamp();
    }

    private void updateTimestamp() {
        this.lastUpdatedAt = LocalDateTime.now();
    }

    protected UUID getId() {
        return id;
    }

    protected void setId(UUID id) {
        this.id = id;
    }

    protected String getAccountId() {
        return accountId;
    }

    protected void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    protected String getSku() {
        return sku;
    }

    protected void setSku(String sku) {
        this.sku = sku;
    }

    protected String getMarketplace() {
        return marketplace;
    }

    protected void setMarketplace(String marketplace) {
        this.marketplace = marketplace;
    }

    protected Integer getQuantity() {
        return quantity;
    }

    protected void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    protected Long getVersion() {
        return version;
    }

    protected void setVersion(Long version) {
        this.version = version;
    }

    protected LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    protected LocalDateTime getCreatedAt() {
        return createdAt;
    }

    protected void setLastUpdatedAt(LocalDateTime lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }

    protected void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
