package com.api.domain.model;

import com.api.domain.exception.StockNotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Stock {
    private UUID id;

    private String accountId;

    private String sku;

    private String marketplace;

    private Integer quantity;

    private Long version;

    private LocalDateTime lastUpdatedAt;

    public Stock() {}

    public Stock(
            UUID id,
            String accountId,
            String sku,
            String marketplace,
            Integer quantity,
            Long version,
            LocalDateTime lastUpdatedAt
    ) {
        this.id = id;
        this.accountId = accountId;
        this.sku = sku;
        this.marketplace = marketplace;
        this.quantity = quantity;
        this.version = version;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public void adjustQuantity(Integer newQuantity) {
        this.quantity = newQuantity;
        this.updateTimestamp();
        this.version++;
    }

    public void decreaseQuantity(Integer amount) {
        if (this.quantity < amount) {
            throw new IllegalStateException("Estoque insuficiente para a operação");
        }
        this.quantity -= amount;
        this.updateTimestamp();
        this.version++;
    }

    public void increaseQuantity(Integer amount) {
        this.quantity += amount;
        this.updateTimestamp();
        this.version++;
    }

    private void updateTimestamp() {
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getMarketplace() {
        return marketplace;
    }

    public void setMarketplace(String marketplace) {
        this.marketplace = marketplace;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(LocalDateTime lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
