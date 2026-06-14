package com.api.application.usecase;

import com.api.adapter.outbound.entity.EventEntity;
import com.api.application.port.inbound.GetInconsistentEventsUseCase;
import com.api.application.port.outbound.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetInconsistentEventsUseCaseImpl implements GetInconsistentEventsUseCase {

    private final EventRepository eventRepository;

    @Override
    public List<EventEntity> execute() {
        return eventRepository.findByStatus("INCONSISTENCY");
    }
}
