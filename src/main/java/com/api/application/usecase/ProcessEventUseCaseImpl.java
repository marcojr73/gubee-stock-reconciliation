package com.api.application.usecase;

import com.api.adapter.inbound.dto.EventRequest;
import com.api.adapter.outbound.entity.EventEntity;
import com.api.application.dto.EventType;
import com.api.application.port.inbound.ProcessEventUseCase;
import com.api.application.port.outbound.EventPublisher;
import com.api.application.port.outbound.EventRepository;
import com.api.domain.model.Event;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProcessEventUseCaseImpl implements ProcessEventUseCase {

    private final EventPublisher eventPublisher;
    private final EventRepository eventRepository;

    public ProcessEventUseCaseImpl(EventPublisher eventPublisher, EventRepository eventRepository) {
        this.eventPublisher = eventPublisher;
        this.eventRepository = eventRepository;
    }

    @Override
    public String execute(EventRequest eventRequest) {
        EventType event = Event.fromString(eventRequest.getType()).createEvent(eventRequest);

        saveEvent(eventRequest, event);

        eventPublisher.publish(event);

        return event.getEventId();
    }

    private void saveEvent(EventRequest eventRequest, EventType event) {
        EventEntity eventEntity = new EventEntity();
        eventEntity.setId(UUID.fromString(event.getEventId()));
        eventEntity.setType(eventRequest.getType());
        eventEntity.setPayload(eventRequest.toString());
        eventEntity.setStatus("PENDING");
        eventRepository.save(eventEntity);
    }
}
