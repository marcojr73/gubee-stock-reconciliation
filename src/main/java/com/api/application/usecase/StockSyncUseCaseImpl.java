package com.api.application.usecase;
import com.api.application.dto.StockSyncEvent;
import com.api.application.port.inbound.StockSyncUseCase;
import com.api.application.port.outbound.EventRepository;
import com.api.application.port.outbound.StockHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockSyncUseCaseImpl implements StockSyncUseCase {

    private final StockHistoryRepository stockHistoryRepository;
    private final EventRepository eventRepository;

    @Override
    @Transactional
    public void execute(StockSyncEvent eventRequest) {
        log.info("Processando STOCK_SYNC para o evento: {}", eventRequest.getEventId());

        if (stockHistoryRepository.existsHistoryByEventId(eventRequest.getEventId())) {
            log.warn("Evento STOCK_SYNC duplicado ignorado: {}", eventRequest.getEventId());
            updateEventStatus(eventRequest.getEventId());
            return;
        }

        stockHistoryRepository.saveHistory(
                eventRequest.getEventId(),
                eventRequest.getAccountId(),
                eventRequest.getSku(),
                eventRequest.getQuantitySent(),
                "STOCK_SYNC",
                null
        );

        log.info("Histórico de sincronização de estoque salvo com sucesso para SKU: {}", eventRequest.getSku());
        updateEventStatus(eventRequest.getEventId());
    }

    private void updateEventStatus(String eventId) {
        eventRepository.findById(UUID.fromString(eventId)).ifPresent(event -> {
            event.setStatus("PROCESSED");
            event.setInconsistency(null);
            eventRepository.save(event);
        });
    }
}
