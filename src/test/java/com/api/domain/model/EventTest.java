package com.api.domain.model;

import com.api.adapter.inbound.dto.EventRequest;
import com.api.application.dto.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EventTest {

    @Test
    @DisplayName("Deve criar OrderCreatedEvent")
    void shouldCreateOrderCreatedEvent() {
        EventRequest request = EventRequest.builder()
                .type("ORDER_CREATED")
                .accountId("acc1")
                .sku("sku1")
                .marketplace("mkt1")
                .externalOrderId("order123")
                .occurredAt(LocalDateTime.now())
                .quantity(5)
                .build();

        EventType event = Event.fromString("ORDER_CREATED").createEvent(request);

        assertInstanceOf(OrderCreatedEvent.class, event);
        OrderCreatedEvent e = (OrderCreatedEvent) event;
        assertEquals("acc1", e.getAccountId());
        assertEquals("sku1", e.getSku());
        assertEquals("order123", e.getExternalOrderId());
        assertEquals(5, e.getQuantity());
    }

    @Test
    @DisplayName("Deve criar OrderCancelledEvent")
    void shouldCreateOrderCancelledEvent() {
        EventRequest request = EventRequest.builder()
                .type("ORDER_CANCELLED")
                .accountId("acc1")
                .sku("sku1")
                .marketplace("mkt1")
                .externalOrderId("order123")
                .occurredAt(LocalDateTime.now())
                .quantity(5)
                .build();

        EventType event = Event.fromString("ORDER_CANCELLED").createEvent(request);

        assertInstanceOf(OrderCancelledEvent.class, event);
        OrderCancelledEvent e = (OrderCancelledEvent) event;
        assertEquals("order123", e.getExternalOrderId());
    }

    @Test
    @DisplayName("Deve criar StockAdjustedEvent")
    void shouldCreateStockAdjustedEvent() {
        EventRequest request = EventRequest.builder()
                .type("STOCK_ADJUSTED")
                .accountId("acc1")
                .sku("sku1")
                .occurredAt(LocalDateTime.now())
                .available(10)
                .reason("INVENTORY")
                .build();

        EventType event = Event.fromString("STOCK_ADJUSTED").createEvent(request);

        assertInstanceOf(StockAdjustedEvent.class, event);
        StockAdjustedEvent e = (StockAdjustedEvent) event;
        assertEquals(10, e.getAvailable());
        assertEquals("INVENTORY", e.getReason());
    }

    @Test
    @DisplayName("Deve criar StockSyncEvent")
    void shouldCreateStockSyncEvent() {
        EventRequest request = EventRequest.builder()
                .type("STOCK_SYNC_SENT")
                .accountId("acc1")
                .sku("sku1")
                .marketplace("mkt1")
                .occurredAt(LocalDateTime.now())
                .quantitySent(100)
                .build();

        EventType event = Event.fromString("STOCK_SYNC_SENT").createEvent(request);

        assertInstanceOf(StockSyncEvent.class, event);
        StockSyncEvent e = (StockSyncEvent) event;
        assertEquals(100, e.getQuantitySent());
    }

    @Test
    @DisplayName("Deve lançar exceção para tipo de evento desconhecido")
    void shouldThrowExceptionForUnknownEventType() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> Event.fromString("UNKNOWN"));
        assertTrue(exception.getMessage().contains("No constant com.api.domain.model.Event.UNKNOWN"));
    }
}
