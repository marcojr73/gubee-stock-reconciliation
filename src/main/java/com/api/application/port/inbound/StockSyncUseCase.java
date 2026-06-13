package com.api.application.port.inbound;

import com.api.application.dto.StockSyncEvent;

public interface StockSyncUseCase {
    void execute(StockSyncEvent eventRequest);
}
