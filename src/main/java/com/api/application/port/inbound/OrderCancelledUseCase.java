package com.api.application.port.inbound;

import com.api.application.dto.OrderCancelledEvent;

public interface OrderCancelledUseCase {
    void execute(OrderCancelledEvent eventRequest);
}
