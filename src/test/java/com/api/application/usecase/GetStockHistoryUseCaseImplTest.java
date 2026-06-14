package com.api.application.usecase;

import com.api.adapter.inbound.dto.StockHistoryResponse;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.domain.model.StockHistory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetStockHistoryUseCaseImplTest {

    @Mock
    private StockHistoryRepository stockHistoryRepository;

    @InjectMocks
    private GetStockHistoryUseCaseImpl getStockHistoryUseCase;

    @Test
    @DisplayName("Deve retornar lista de StockHistoryResponse")
    void shouldReturnStockHistoryResponseList() {
        StockHistory h1 = new StockHistory(UUID.randomUUID(), "ev1", "acc1", "sku1", 10, "ORDER_CREATED", "o1", LocalDateTime.now());
        when(stockHistoryRepository.getHistoryByAccountIdAndSku("acc1", "sku1")).thenReturn(List.of(h1));

        List<StockHistoryResponse> result = getStockHistoryUseCase.execute("acc1", "sku1");

        assertEquals(1, result.size());
        assertEquals("ORDER_CREATED", result.get(0).getEventType());
    }
}
