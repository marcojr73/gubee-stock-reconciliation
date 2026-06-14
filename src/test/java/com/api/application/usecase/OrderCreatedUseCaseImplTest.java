package com.api.application.usecase;

import com.api.adapter.outbound.entity.EventEntity;
import com.api.application.dto.OrderCreatedEvent;
import com.api.application.port.outbound.EventRepository;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.exception.InvalidStockException;
import com.api.domain.model.Stock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderCreatedUseCaseImplTest {

    @Mock
    private StockRepository stockRepository;
    @Mock
    private StockHistoryRepository stockHistoryRepository;
    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private OrderCreatedUseCaseImpl orderCreatedUseCase;

    private OrderCreatedEvent event;
    private String eventId;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID().toString();
        event = new OrderCreatedEvent(
                eventId, "ORDER_CREATED", LocalDateTime.now(), "mkt1", "acc1", "order123", "sku1", 5
        );
    }

    @Test
    @DisplayName("Deve ignorar evento duplicado")
    void shouldIgnoreDuplicateEvent() {
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(true);
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        orderCreatedUseCase.execute(event);

        verify(stockRepository, never()).save(any());
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("PROCESSED")));
    }

    @Test
    @DisplayName("Deve marcar inconsistência se ordem já existir no histórico")
    void shouldMarkInconsistencyIfOrderAlreadyExists() {
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(false);
        when(stockHistoryRepository.getHistoryByAccountIdAndSku("acc1", "sku1"))
                .thenReturn(Collections.singletonList(
                        new com.api.domain.model.StockHistory(UUID.randomUUID(), "old-ev", "acc1", "sku1", 5, "ORDER_CREATED", "order123", LocalDateTime.now())
                ));
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        orderCreatedUseCase.execute(event);

        verify(stockRepository, never()).save(any());
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("INCONSISTENCY")));
    }

    @Test
    @DisplayName("Deve diminuir estoque e salvar histórico com sucesso")
    void shouldDecreaseStockAndSaveHistorySuccessfully() {
        Stock stock = new Stock(UUID.randomUUID(), "acc1", "sku1", "mkt1", 10, 1L, LocalDateTime.now());
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(false);
        when(stockHistoryRepository.getHistoryByAccountIdAndSku("acc1", "sku1")).thenReturn(Collections.emptyList());
        when(stockRepository.findByAccountIdAndSku("acc1", "sku1")).thenReturn(Optional.of(stock));
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        orderCreatedUseCase.execute(event);

        verify(stockRepository).save(argThat(s -> s.getQuantity() == 5));
        verify(stockHistoryRepository).saveHistory(eq(eventId), eq("acc1"), eq("sku1"), eq(5), eq("ORDER_CREATED"), eq("order123"));
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("PROCESSED")));
    }

    @Test
    @DisplayName("Deve lançar InvalidStockException se o estoque ficar negativo após atualização")
    void shouldThrowExceptionIfStockBecomesNegative() {
        Stock stock = new Stock(UUID.randomUUID(), "acc1", "sku1", "mkt1", 5, 1L, LocalDateTime.now());
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(false);
        when(stockHistoryRepository.getHistoryByAccountIdAndSku("acc1", "sku1")).thenReturn(Collections.emptyList());
        when(stockRepository.findByAccountIdAndSku("acc1", "sku1")).thenReturn(Optional.of(stock));

        Stock stockNeg = new Stock(UUID.randomUUID(), "acc1", "sku1", "mkt1", -1, 1L, LocalDateTime.now());
        when(stockRepository.findByAccountIdAndSku("acc1", "sku1"))
                .thenReturn(Optional.of(stock))
                .thenReturn(Optional.of(stockNeg));

        assertThrows(InvalidStockException.class, () -> orderCreatedUseCase.execute(event));
    }
}
