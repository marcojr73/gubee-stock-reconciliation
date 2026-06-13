package com.api.application.port.inbound;

import com.api.application.dto.StockRestoredEvent;

public interface StockRestoredUseCase {
    void execute(StockRestoredEvent eventRequest);
}
