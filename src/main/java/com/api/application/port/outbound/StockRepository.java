package com.api.application.port.outbound;

import com.api.domain.model.Stock;
import java.util.Optional;

public interface StockRepository {
    void save(Stock stock);
    Optional<Stock> findByAccountIdAndSku(String accountId, String sku);
}
