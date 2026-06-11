package com.api.adapter.inbound.controller;

import com.api.adapter.inbound.dto.StockHistoryResponse;
import com.api.adapter.inbound.dto.StockResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/stocks")
public class StockController {

    @GetMapping("/{accountId}/{sku}")
    public ResponseEntity<StockResponse> getStock(
            @PathVariable String accountId,
            @PathVariable String sku
    ) {
        return ResponseEntity.ok(StockResponse.builder().build());
    }

    @GetMapping("/{accountId}/{sku}/history")
    public ResponseEntity<List<StockHistoryResponse>> getStockHistory(
            @PathVariable String accountId,
            @PathVariable String sku
    ) {
        return ResponseEntity.ok(List.of());
    }
}
