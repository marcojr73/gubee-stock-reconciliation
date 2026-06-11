package com.api.application.port.outbound;

import com.api.application.dto.EventType;

public interface EventPublisher {
    void publish(EventType eventRequest);
}
