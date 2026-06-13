package com.api.application.port.inbound;

import com.api.application.dto.OrderCreatedEvent;

public interface OrderCreatedUseCase {
    void execute(OrderCreatedEvent eventRequest);
}
