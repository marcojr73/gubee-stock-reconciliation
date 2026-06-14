package com.api.application.usecase;

import com.api.application.dto.StockAdjustedEvent;
import com.api.application.port.inbound.StockAdjustUseCase;
import com.api.application.port.outbound.EventRepository;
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
    private final EventRepository eventRepository;

    public StockAdjustUseCaseImpl(StockRepository stockRepository, StockHistoryRepository stockHistoryRepository, EventRepository eventRepository) {
        this.stockRepository = stockRepository;
        this.stockHistoryRepository = stockHistoryRepository;
        this.eventRepository = eventRepository;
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
            updateEventStatus(eventRequest.getEventId(), "PROCESSED", null);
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

        try {
            stock.adjustQuantity(eventRequest.getAvailable());
        } catch (Exception e) {
            log.error("Erro ao ajustar quantidade: {}", e.getMessage());
            updateEventStatus(eventRequest.getEventId(), "INCONSISTENCY", e.getMessage());
            return;
        }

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
        updateEventStatus(eventRequest.getEventId(), "PROCESSED", null);
    }

    private void updateEventStatus(String eventId, String status, String inconsistency) {
        eventRepository.findById(UUID.fromString(eventId)).ifPresent(event -> {
            event.setStatus(status);
            event.setInconsistency(inconsistency);
            eventRepository.save(event);
        });
    }
}
