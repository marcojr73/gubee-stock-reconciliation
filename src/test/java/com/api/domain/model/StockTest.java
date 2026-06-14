package com.api.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class StockTest {

    @Test
    @DisplayName("Deve ajustar a quantidade e incrementar a versão")
    void shouldAdjustQuantity() {
        Stock stock = new Stock(UUID.randomUUID(), "acc1", "sku1", "mkt1", 10, 1L, LocalDateTime.now());
        
        stock.adjustQuantity(20);
        
        assertEquals(20, stock.getQuantity());
        assertEquals(2L, stock.getVersion());
        assertNotNull(stock.getLastUpdatedAt());
    }

    @Test
    @DisplayName("Deve diminuir a quantidade")
    void shouldDecreaseQuantity() {
        Stock stock = new Stock(UUID.randomUUID(), "acc1", "sku1", "mkt1", 10, 1L, LocalDateTime.now());
        
        stock.decreaseQuantity(3);
        
        assertEquals(7, stock.getQuantity());
        assertEquals(2L, stock.getVersion());
    }

    @Test
    @DisplayName("Deve lançar exceção ao diminuir quantidade além do disponível")
    void shouldThrowExceptionWhenDecreasingMoreThanAvailable() {
        Stock stock = new Stock(UUID.randomUUID(), "acc1", "sku1", "mkt1", 5, 1L, LocalDateTime.now());
        
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> stock.decreaseQuantity(10));
        assertEquals("Estoque insuficiente para a operação", exception.getMessage());
    }

    @Test
    @DisplayName("Deve aumentar a quantidade")
    void shouldIncreaseQuantity() {
        Stock stock = new Stock(UUID.randomUUID(), "acc1", "sku1", "mkt1", 10, 1L, LocalDateTime.now());
        
        stock.increaseQuantity(5);
        
        assertEquals(15, stock.getQuantity());
        assertEquals(2L, stock.getVersion());
    }
}
