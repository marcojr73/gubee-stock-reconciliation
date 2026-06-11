package com.api.application.port.outbound;

import com.api.application.dto.Event;

public interface EventPublisher {
    void publish(Event eventRequest);
}
