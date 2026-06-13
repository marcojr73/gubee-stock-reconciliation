package com.api.application.usecase;

import com.api.application.dto.OrderCancelledEvent;
import com.api.application.port.inbound.OrderCancelledUseCase;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.exception.StockNotFoundException;
import com.api.domain.model.Stock;
import com.api.domain.model.StockHistory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderCancelledUseCaseImpl implements OrderCancelledUseCase {

    private final StockRepository stockRepository;
    private final StockHistoryRepository stockHistoryRepository;

    @Override
    @Transactional
    public void execute(OrderCancelledEvent eventRequest) {
        log.info("Processando ORDER_CANCELLED para o evento: {}", eventRequest.getEventId());

        if (stockHistoryRepository.existsHistoryByEventId(eventRequest.getEventId())) {
            log.warn("Evento ORDER_CANCELLED duplicado ignorado: {}", eventRequest.getEventId());
            return;
        }

        boolean orderIdAlreadyProcessed = stockHistoryRepository.existsHistoryByExternalOrderIdAndSkuAndAccountId(
                eventRequest.getExternalOrderId(),
                eventRequest.getSku(),
                eventRequest.getAccountId()
        );

        if (orderIdAlreadyProcessed) {
            log.warn("Evento ORDER_CANCELLED duplicado ignorado: {}", eventRequest.getEventId());
            return;
        }

        List<StockHistory> stockHistory = stockHistoryRepository.getHistoryByAccountIdAndSku(
                eventRequest.getAccountId(),
                eventRequest.getSku()
        );

        StockHistory.validateOrderHasBeenCreated(stockHistory, eventRequest.getExternalOrderId());

        Stock stock = stockRepository.findByAccountIdAndSku(eventRequest.getAccountId(), eventRequest.getSku())
                .orElseThrow(() -> new StockNotFoundException("Estoque não encontrado para SKU: " + eventRequest.getSku()));

        stock.increaseQuantity(eventRequest.getQuantity());
        stockRepository.save(stock);

        registerHistory(eventRequest);
        log.info("Cancelamento processado e estoque recomposto para SKU: {}", eventRequest.getSku());
    }

    private void registerHistory(OrderCancelledEvent eventRequest) {
        stockHistoryRepository.saveHistory(
                eventRequest.getEventId(),
                eventRequest.getAccountId(),
                eventRequest.getSku(),
                eventRequest.getQuantity(),
                "ORDER_CANCELLED",
                eventRequest.getExternalOrderId()
        );
    }
}
