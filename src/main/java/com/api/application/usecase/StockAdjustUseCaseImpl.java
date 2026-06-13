package com.api.application.usecase;

import com.api.application.dto.StockAdjustedEvent;
import com.api.application.port.inbound.StockAdjustUseCase;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.model.Stock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
public class StockAdjustUseCaseImpl implements StockAdjustUseCase {

    private final StockRepository stockRepository;
    private final StockHistoryRepository stockHistoryRepository;

    public StockAdjustUseCaseImpl(StockRepository stockRepository, StockHistoryRepository stockHistoryRepository) {
        this.stockRepository = stockRepository;
        this.stockHistoryRepository = stockHistoryRepository;
    }

    @Override
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttempts = 3
    )
    @Transactional
    public void execute(StockAdjustedEvent eventRequest) {
        log.info("Processando ajuste de estoque para o evento: {}", eventRequest.getEventId());

        if (stockHistoryRepository.existsHistoryByEventId(eventRequest.getEventId())) {
            log.warn("Evento {} já processado. Ignorando para garantir idempotência.", eventRequest.getEventId());
            return;
        }

        Stock stock = stockRepository.findByAccountIdAndSku(eventRequest.getAccountId(), eventRequest.getSku())
                .orElseGet(() -> new Stock(
                        UUID.randomUUID(),
                        eventRequest.getAccountId(),
                        eventRequest.getSku(),
                        null,
                        0,
                        0L,
                        null
                ));

        stock.adjustQuantity(eventRequest.getAvailable());
        stockRepository.save(stock);

        stockHistoryRepository.saveHistory(
                eventRequest.getEventId(),
                eventRequest.getAccountId(),
                eventRequest.getSku(),
                eventRequest.getAvailable(),
                eventRequest.getReason(),
                null
        );

        log.info("Estoque ajustado com sucesso para accountId: {} e sku: {}", eventRequest.getAccountId(), eventRequest.getSku());
    }
}
