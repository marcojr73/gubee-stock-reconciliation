package com.api.application.port.inbound;

import com.api.adapter.inbound.dto.EventRequest;

public interface ProcessEventUseCase {
    String execute(EventRequest eventRequest);
}
