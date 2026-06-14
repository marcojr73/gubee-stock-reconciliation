package com.api.application.usecase;

import com.api.adapter.outbound.entity.EventEntity;
import com.api.application.dto.OrderCancelledEvent;
import com.api.application.port.outbound.EventRepository;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.model.Stock;
import com.api.domain.model.StockHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderCancelledUseCaseImplTest {

    @Mock
    private StockRepository stockRepository;
    @Mock
    private StockHistoryRepository stockHistoryRepository;
    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private OrderCancelledUseCaseImpl orderCancelledUseCase;

    private OrderCancelledEvent event;
    private String eventId;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID().toString();
        event = new OrderCancelledEvent(
                eventId, "ORDER_CANCELLED", LocalDateTime.now(), "mkt1", "acc1", "order123", "sku1", 5
        );
    }

    @Test
    @DisplayName("Deve ignorar cancelamento se o evento já foi processado (idempotência)")
    void shouldIgnoreDuplicateEvent() {
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(true);
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        orderCancelledUseCase.execute(event);

        verify(stockRepository, never()).save(any());
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("PROCESSED")));
    }

    @Test
    @DisplayName("Deve marcar inconsistência se a ordem original não foi encontrada")
    void shouldMarkInconsistencyIfOriginalOrderNotFound() {
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(false);
        when(stockHistoryRepository.getHistoryByAccountIdAndSku("acc1", "sku1")).thenReturn(Collections.emptyList());
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        orderCancelledUseCase.execute(event);

        verify(stockRepository, never()).save(any());
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("INCONSISTENCY")));
    }

    @Test
    @DisplayName("Deve marcar inconsistência se a ordem já foi cancelada anteriormente")
    void shouldMarkInconsistencyIfOrderAlreadyCancelled() {
        StockHistory created = new StockHistory(UUID.randomUUID(), "ev1", "acc1", "sku1", 5, "ORDER_CREATED", "order123", LocalDateTime.now());
        StockHistory cancelled = new StockHistory(UUID.randomUUID(), "ev2", "acc1", "sku1", 5, "ORDER_CANCELLED", "order123", LocalDateTime.now());
        
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(false);
        when(stockHistoryRepository.getHistoryByAccountIdAndSku("acc1", "sku1")).thenReturn(List.of(created, cancelled));
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        orderCancelledUseCase.execute(event);

        verify(stockRepository, never()).save(any());
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("INCONSISTENCY")));
    }

    @Test
    @DisplayName("Deve aumentar o estoque e salvar histórico ao cancelar com sucesso")
    void shouldIncreaseStockAndSaveHistorySuccessfully() {
        StockHistory created = new StockHistory(UUID.randomUUID(), "ev1", "acc1", "sku1", 5, "ORDER_CREATED", "order123", LocalDateTime.now());
        Stock stock = new Stock(UUID.randomUUID(), "acc1", "sku1", "mkt1", 10, 1L, LocalDateTime.now());

        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(false);
        when(stockHistoryRepository.getHistoryByAccountIdAndSku("acc1", "sku1")).thenReturn(List.of(created));
        when(stockRepository.findByAccountIdAndSku("acc1", "sku1")).thenReturn(Optional.of(stock));
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        orderCancelledUseCase.execute(event);

        verify(stockRepository).save(argThat(s -> s.getQuantity() == 15));
        verify(stockHistoryRepository).saveHistory(eq(eventId), eq("acc1"), eq("sku1"), eq(5), eq("ORDER_CANCELLED"), eq("order123"));
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("PROCESSED")));
    }
}
