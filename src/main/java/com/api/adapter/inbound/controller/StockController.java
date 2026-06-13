package com.api.adapter.inbound.controller;

import com.api.adapter.inbound.dto.StockHistoryResponse;
import com.api.adapter.inbound.dto.StockResponse;
import com.api.application.port.inbound.GetStockUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/stocks")
public class StockController {

    private final GetStockUseCase getStockUseCase;

    public StockController(GetStockUseCase getStockUseCase) {
        this.getStockUseCase = getStockUseCase;
    }

    @GetMapping("/{accountId}/{sku}")
    public ResponseEntity<StockResponse> getStock(
            @PathVariable String accountId,
            @PathVariable String sku
    ) {
        return ResponseEntity.ok(getStockUseCase.execute(accountId, sku));
    }

    @GetMapping("/{accountId}/{sku}/history")
    public ResponseEntity<List<StockHistoryResponse>> getStockHistory(
            @PathVariable String accountId,
            @PathVariable String sku
    ) {
        return ResponseEntity.ok(List.of());
    }
}
