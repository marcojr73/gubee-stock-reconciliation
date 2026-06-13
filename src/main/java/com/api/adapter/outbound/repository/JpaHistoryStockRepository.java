package com.api.adapter.outbound.repository;

import com.api.adapter.outbound.entity.StockHistoryEntity;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.domain.model.StockHistory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class JpaHistoryStockRepository implements StockHistoryRepository {

    private final SpringDataStockHistoryRepository repository;

    public JpaHistoryStockRepository(SpringDataStockHistoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public void saveHistory(String eventId, String accountId, String sku, Integer quantity, String reason, String externalOrderId) {
        StockHistoryEntity history = StockHistoryEntity.builder()
                .id(UUID.randomUUID())
                .eventId(eventId)
                .accountId(accountId)
                .sku(sku)
                .quantity(quantity)
                .reason(reason)
                .externalOrderId(externalOrderId)
                .build();
        repository.save(history);
    }

    @Override
    public boolean existsHistoryByEventId(String eventId) {
        return repository.existsByEventId(eventId);
    }

    @Override
    public boolean existsHistoryByExternalOrderIdAndSkuAndAccountId(String externalOrderId, String sku, String accountId) {
        return repository.existsHistoryByExternalOrderIdAndSkuAndAccountId(externalOrderId, sku, accountId);
    }

    public List<StockHistory> getByAccountId(String accountId) {
        List<StockHistoryEntity> stockHistory = repository.getByAccountId(accountId);

        return stockHistory.stream()
                .map(this::toDomain)
                .toList();
    }

    public List<StockHistory> getHistoryByAccountIdAndSku(String accountId, String sku) {
        List<StockHistoryEntity> stockHistory =  repository.getHistoryByAccountIdAndSku(accountId, sku);

        return stockHistory.stream()
                .map(this::toDomain)
                .toList();
    }

    private StockHistory toDomain(StockHistoryEntity entity) {
        return new StockHistory(
                entity.getId(),
                entity.getEventId(),
                entity.getAccountId(),
                entity.getSku(),
                entity.getQuantity(),
                entity.getReason(),
                entity.getExternalOrderId(),
                entity.getCreatedAt()
        );
    }
}
