package com.api.application.usecase;

import com.api.adapter.inbound.dto.StockResponse;
import com.api.application.port.inbound.GetStockUseCase;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.exception.StockNotFoundException;
import com.api.domain.model.Stock;
import org.springframework.stereotype.Service;

@Service
public class GetStockUseCaseImpl implements GetStockUseCase {

    private final StockRepository stockRepository;

    public GetStockUseCaseImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public StockResponse execute(String accountId, String sku) {
        Stock stock = stockRepository.findByAccountIdAndSku(accountId, sku)
                .orElseThrow(() -> new StockNotFoundException(
                        String.format("Estoque não encontrado para accountId: %s e sku: %s", accountId, sku)));

        return StockResponse.builder()
                .accountId(stock.getAccountId())
                .sku(stock.getSku())
                .quantity(stock.getQuantity())
                .lastUpdatedAt(stock.getLastUpdatedAt())
                .build();
    }
}
