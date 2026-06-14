package com.api.application.usecase;

import com.api.adapter.outbound.entity.EventEntity;
import com.api.application.dto.StockSyncEvent;
import com.api.application.port.outbound.EventRepository;
import com.api.application.port.outbound.StockHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockSyncUseCaseImplTest {

    @Mock
    private StockHistoryRepository stockHistoryRepository;
    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private StockSyncUseCaseImpl stockSyncUseCase;

    private StockSyncEvent event;
    private String eventId;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID().toString();
        event = new StockSyncEvent(
                eventId, "STOCK_SYNC", LocalDateTime.now(), "mkt1", "acc1", "sku1", 100
        );
    }

    @Test
    @DisplayName("Deve ignorar se já processado")
    void shouldIgnoreIfAlreadyProcessed() {
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(true);
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        stockSyncUseCase.execute(event);

        verify(stockHistoryRepository, never()).saveHistory(any(), any(), any(), any(), any(), any());
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("PROCESSED")));
    }

    @Test
    @DisplayName("Deve salvar histórico de sincronização com sucesso")
    void shouldSaveHistorySuccessfully() {
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(false);
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        stockSyncUseCase.execute(event);

        verify(stockHistoryRepository).saveHistory(eq(eventId), eq("acc1"), eq("sku1"), eq(100), eq("STOCK_SYNC"), isNull());
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("PROCESSED")));
    }
}
