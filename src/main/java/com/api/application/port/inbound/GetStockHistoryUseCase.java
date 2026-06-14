package com.api.application.port.inbound;

import com.api.adapter.inbound.dto.StockHistoryResponse;

import java.util.List;

public interface GetStockHistoryUseCase {
    List<StockHistoryResponse> execute(String accountId, String sku);
}
