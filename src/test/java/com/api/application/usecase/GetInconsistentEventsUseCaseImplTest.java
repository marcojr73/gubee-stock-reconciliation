package com.api.application.usecase;

import com.api.adapter.outbound.entity.EventEntity;
import com.api.application.port.outbound.EventRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetInconsistentEventsUseCaseImplTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private GetInconsistentEventsUseCaseImpl getInconsistentEventsUseCase;

    @Test
    @DisplayName("Deve retornar lista de eventos inconsistentes")
    void shouldReturnInconsistentEvents() {
        EventEntity e1 = new EventEntity();
        e1.setStatus("INCONSISTENCY");
        when(eventRepository.findByStatus("INCONSISTENCY")).thenReturn(List.of(e1));

        List<EventEntity> result = getInconsistentEventsUseCase.execute();

        assertEquals(1, result.size());
        assertEquals("INCONSISTENCY", result.get(0).getStatus());
    }
}
