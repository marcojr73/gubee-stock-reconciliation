package com.api.application.port.outbound;

import com.api.domain.model.StockHistory;

import java.util.List;

public interface StockHistoryRepository {
    void saveHistory(String eventId, String accountId, String sku, Integer quantity, String reason, String externalOrderId);
    boolean existsHistoryByEventId(String eventId);
    boolean existsHistoryByExternalOrderIdAndSkuAndAccountId(String externalOrderId, String sku, String accountId);
    List<StockHistory> getByAccountId(String accountId);
    List<StockHistory> getHistoryByAccountIdAndSku(String accountId, String sku);
}
