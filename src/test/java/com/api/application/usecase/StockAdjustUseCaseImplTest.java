package com.api.application.usecase;

import com.api.adapter.outbound.entity.EventEntity;
import com.api.application.dto.StockAdjustedEvent;
import com.api.application.port.outbound.EventRepository;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.model.Stock;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockAdjustUseCaseImplTest {

    @Mock
    private StockRepository stockRepository;
    @Mock
    private StockHistoryRepository stockHistoryRepository;
    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private StockAdjustUseCaseImpl stockAdjustUseCase;

    private StockAdjustedEvent event;
    private String eventId;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID().toString();
        event = new StockAdjustedEvent(
                eventId, "STOCK_ADJUSTED", LocalDateTime.now(), "acc1", "sku1", 20, "REASON"
        );
    }

    @Test
    @DisplayName("Deve ignorar se já processado")
    void shouldIgnoreIfAlreadyProcessed() {
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(true);
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        stockAdjustUseCase.execute(event);

        verify(stockRepository, never()).save(any());
        verify(eventRepository).save(argThat(e -> e.getStatus().equals("PROCESSED")));
    }

    @Test
    @DisplayName("Deve ajustar estoque existente")
    void shouldAdjustExistingStock() {
        Stock stock = new Stock(UUID.randomUUID(), "acc1", "sku1", "mkt1", 10, 1L, LocalDateTime.now());
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(false);
        when(stockRepository.findByAccountIdAndSku("acc1", "sku1")).thenReturn(Optional.of(stock));
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        stockAdjustUseCase.execute(event);

        verify(stockRepository).save(argThat(s -> s.getQuantity() == 20));
        verify(stockHistoryRepository).saveHistory(eq(eventId), eq("acc1"), eq("sku1"), eq(20), eq("REASON"), isNull());
    }

    @Test
    @DisplayName("Deve criar novo estoque se não existir e ajustar")
    void shouldCreateNewStockAndAdjust() {
        when(stockHistoryRepository.existsHistoryByEventId(eventId)).thenReturn(false);
        when(stockRepository.findByAccountIdAndSku("acc1", "sku1")).thenReturn(Optional.empty());
        when(eventRepository.findById(UUID.fromString(eventId))).thenReturn(Optional.of(new EventEntity()));

        stockAdjustUseCase.execute(event);

        verify(stockRepository).save(argThat(s -> s.getQuantity() == 20 && s.getAccountId().equals("acc1")));
        verify(stockHistoryRepository).saveHistory(eq(eventId), eq("acc1"), eq("sku1"), eq(20), eq("REASON"), isNull());
    }
}
