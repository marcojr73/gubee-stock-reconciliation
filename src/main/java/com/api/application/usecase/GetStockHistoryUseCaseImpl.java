package com.api.application.usecase;

import com.api.adapter.inbound.dto.StockHistoryResponse;
import com.api.application.port.inbound.GetStockHistoryUseCase;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.domain.model.StockHistory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetStockHistoryUseCaseImpl implements GetStockHistoryUseCase {

    private final StockHistoryRepository stockHistoryRepository;

    public GetStockHistoryUseCaseImpl(StockHistoryRepository stockHistoryRepository) {
        this.stockHistoryRepository = stockHistoryRepository;
    }

    @Override
    public List<StockHistoryResponse> execute(String accountId, String sku) {
        List<StockHistory> historyList = stockHistoryRepository.getHistoryByAccountIdAndSku(accountId, sku);

        return historyList.stream()
                .map(history -> StockHistoryResponse.builder()
                        .eventType(history.getReason())
                        .quantityAfter(history.getQuantity())
                        .occurredAt(history.getCreatedAt())
                        .build())
                .toList();
    }
}
