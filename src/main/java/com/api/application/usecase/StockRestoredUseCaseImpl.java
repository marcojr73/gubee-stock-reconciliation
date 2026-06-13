package com.api.application.usecase;

import com.api.application.dto.StockRestoredEvent;
import com.api.application.port.inbound.StockRestoredUseCase;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.exception.StockNotFoundException;
import com.api.domain.model.Stock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockRestoredUseCaseImpl implements StockRestoredUseCase {

    private final StockRepository stockRepository;
    private final StockHistoryRepository stockHistoryRepository;


    @Override
    @Transactional
    public void execute(StockRestoredEvent eventRequest) {
        log.info("Processando MARKETPLACE_STOCK_RESTORED para o evento: {}", eventRequest.getEventId());

        if (stockHistoryRepository.existsHistoryByEventId(eventRequest.getEventId())) {
            log.warn("Evento MARKETPLACE_STOCK_RESTORED duplicado ignorado: {}", eventRequest.getEventId());
            return;
        }

        Stock stock = stockRepository.findByAccountIdAndSku(eventRequest.getAccountId(), eventRequest.getSku())
                .orElseThrow(() -> new StockNotFoundException("Estoque não encontrado para SKU: " + eventRequest.getSku()));

        stock.increaseQuantity(eventRequest.getQuantity());
        stockRepository.save(stock);

        stockHistoryRepository.saveHistory(
                eventRequest.getEventId(),
                eventRequest.getAccountId(),
                eventRequest.getSku(),
                eventRequest.getQuantity(),
                "MARKETPLACE_STOCK_RESTORED",
                eventRequest.getExternalOrderId()
        );

        log.info("Restauração de estoque via marketplace processada para SKU: {}", eventRequest.getSku());
    }
}
