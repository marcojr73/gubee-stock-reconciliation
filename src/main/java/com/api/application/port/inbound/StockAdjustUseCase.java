package com.api.application.port.inbound;

import com.api.application.dto.StockAdjustedEvent;

public interface StockAdjustUseCase {
    void execute(StockAdjustedEvent eventRequest);
}
