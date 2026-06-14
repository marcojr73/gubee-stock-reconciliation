package com.api.application.usecase;

import com.api.adapter.inbound.dto.StockResponse;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.exception.StockNotFoundException;
import com.api.domain.model.Stock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetStockUseCaseImplTest {

    @Mock
    private StockRepository stockRepository;

    @InjectMocks
    private GetStockUseCaseImpl getStockUseCase;

    @Test
    @DisplayName("Deve retornar StockResponse quando o estoque existe")
    void shouldReturnStockResponseWhenStockExists() {
        Stock stock = new Stock(UUID.randomUUID(), "acc1", "sku1", "mkt1", 10, 1L, LocalDateTime.now());
        when(stockRepository.findByAccountIdAndSku("acc1", "sku1")).thenReturn(Optional.of(stock));

        StockResponse response = getStockUseCase.execute("acc1", "sku1");

        assertEquals("acc1", response.getAccountId());
        assertEquals("sku1", response.getSku());
        assertEquals(10, response.getQuantity());
    }

    @Test
    @DisplayName("Deve lançar StockNotFoundException quando o estoque não existe")
    void shouldThrowExceptionWhenStockDoesNotExist() {
        when(stockRepository.findByAccountIdAndSku("acc1", "sku1")).thenReturn(Optional.empty());

        assertThrows(StockNotFoundException.class, () -> getStockUseCase.execute("acc1", "sku1"));
    }
}
