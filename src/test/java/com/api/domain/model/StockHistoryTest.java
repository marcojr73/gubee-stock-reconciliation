package com.api.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class StockHistoryTest {

    @Test
    @DisplayName("Deve identificar se o pedido foi criado")
    void shouldIdentifyIfOrderWasCreated() {
        StockHistory history1 = new StockHistory(UUID.randomUUID(), "ev1", "acc1", "sku1", 2, "ORDER_CREATED", "order123", LocalDateTime.now());
        StockHistory history2 = new StockHistory(UUID.randomUUID(), "ev2", "acc1", "sku1", 1, "STOCK_ADJUSTED", null, LocalDateTime.now());
        List<StockHistory> historyList = List.of(history1, history2);

        assertTrue(StockHistory.isOrderHasBeenCreated(historyList, "order123"));
        assertFalse(StockHistory.isOrderHasBeenCreated(historyList, "order456"));
    }

    @Test
    @DisplayName("Deve identificar se o pedido foi cancelado")
    void shouldIdentifyIfOrderWasCancelled() {
        StockHistory history1 = new StockHistory(UUID.randomUUID(), "ev1", "acc1", "sku1", 2, "ORDER_CANCELLED", "order123", LocalDateTime.now());
        List<StockHistory> historyList = List.of(history1);

        assertTrue(StockHistory.isOrderHasBeenCancelled(historyList, "order123"));
        assertFalse(StockHistory.isOrderHasBeenCancelled(historyList, "order456"));
    }

    @Test
    @DisplayName("Deve retornar falso se a lista de histórico estiver vazia")
    void shouldReturnFalseIfHistoryListIsEmpty() {
        assertFalse(StockHistory.isOrderHasBeenCreated(Collections.emptyList(), "order123"));
        assertFalse(StockHistory.isOrderHasBeenCancelled(Collections.emptyList(), "order123"));
    }
}
