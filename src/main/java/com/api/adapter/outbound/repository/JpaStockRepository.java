package com.api.adapter.outbound.repository;

import com.api.adapter.outbound.entity.StockEntity;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.model.Stock;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class JpaStockRepository implements StockRepository {

    private final SpringDataStockRepository repository;

    public JpaStockRepository(SpringDataStockRepository repository, SpringDataStockHistoryRepository historyRepository) {
        this.repository = repository;
    }

    @Override
    public void save(Stock stock) {
        StockEntity entity = toEntity(stock);
        repository.save(entity);
    }

    @Override
    public Optional<Stock> findByAccountIdAndSku(String accountId, String sku) {
        return repository.findByAccountIdAndSku(accountId, sku)
                .map(this::toDomain);
    }

    private StockEntity toEntity(Stock stock) {
        StockEntity entity = repository.findById(stock.getId()).orElse(new StockEntity());
        entity.setId(stock.getId());
        entity.setAccountId(stock.getAccountId());
        entity.setSku(stock.getSku());
        entity.setQuantity(stock.getQuantity());
        return entity;
    }

    private Stock toDomain(StockEntity entity) {
        return new Stock(
                entity.getId(),
                entity.getAccountId(),
                entity.getSku(),
                null,
                entity.getQuantity(),
                entity.getVersion(),
                entity.getUpdatedAt()
        );
    }
}
