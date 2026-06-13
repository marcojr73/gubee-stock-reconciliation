package com.api.application.usecase;

import com.api.adapter.inbound.dto.EventRequest;
import com.api.application.dto.EventType;
import com.api.application.port.inbound.ProcessEventUseCase;
import com.api.application.port.outbound.EventPublisher;
import com.api.domain.model.Event;
import org.springframework.stereotype.Service;

@Service
public class ProcessEventUseCaseImpl implements ProcessEventUseCase {

    private final EventPublisher eventPublisher;

    public ProcessEventUseCaseImpl(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public String execute(EventRequest eventRequest) {
        EventType event = Event.fromString(eventRequest.getType()).createEvent(eventRequest);

        eventPublisher.publish(event);

        return event.getEventId();
    }
}
