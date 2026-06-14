package com.api.application.usecase;

import com.api.adapter.inbound.dto.EventRequest;
import com.api.application.port.outbound.EventPublisher;
import com.api.application.port.outbound.EventRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ProcessEventUseCaseImplTest {

    @Mock
    private EventPublisher eventPublisher;
    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private ProcessEventUseCaseImpl processEventUseCase;

    @Test
    @DisplayName("Deve processar evento, salvar e publicar")
    void shouldProcessSaveAndPublishEvent() {
        EventRequest request = EventRequest.builder()
                .type("ORDER_CREATED")
                .accountId("acc1")
                .sku("sku1")
                .marketplace("mkt1")
                .externalOrderId("order123")
                .occurredAt(LocalDateTime.now())
                .quantity(5)
                .build();

        String eventId = processEventUseCase.execute(request);

        assertNotNull(eventId);
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("PENDING") && e.getType().equals("ORDER_CREATED")));
        verify(eventPublisher).publish(any());
    }
}
