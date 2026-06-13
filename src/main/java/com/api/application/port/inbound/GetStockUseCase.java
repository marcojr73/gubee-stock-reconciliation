package com.api.application.port.inbound;

import com.api.adapter.inbound.dto.StockResponse;

public interface GetStockUseCase {
    StockResponse execute(String accountId, String sku);
}
