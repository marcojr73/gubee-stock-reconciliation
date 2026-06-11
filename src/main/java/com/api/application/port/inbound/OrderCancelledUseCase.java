package com.api.application.port.inbound;

import com.api.adapter.inbound.dto.EventRequest;

public interface OrderCancelledUseCase {
    void execute(EventRequest eventRequest);
}
