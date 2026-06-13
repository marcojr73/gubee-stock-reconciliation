package com.api.adapter.outbound.repository;

import com.api.adapter.outbound.entity.StockHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SpringDataStockHistoryRepository extends JpaRepository<StockHistoryEntity, UUID> {
    boolean existsByEventId(String eventId);
    boolean existsHistoryByExternalOrderIdAndSkuAndAccountId(String externalOrderId, String sku, String accountId);
    List<StockHistoryEntity> getByAccountId(String accountId);
    List<StockHistoryEntity> getHistoryByAccountIdAndSku(String accountId, String sku);
}
