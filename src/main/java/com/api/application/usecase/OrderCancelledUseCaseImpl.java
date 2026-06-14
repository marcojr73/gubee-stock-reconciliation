package com.api.application.usecase;

import com.api.application.dto.OrderCancelledEvent;
import com.api.application.port.inbound.OrderCancelledUseCase;
import com.api.application.port.outbound.EventRepository;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.model.Stock;
import com.api.domain.model.StockHistory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderCancelledUseCaseImpl implements OrderCancelledUseCase {

    private final StockRepository stockRepository;
    private final StockHistoryRepository stockHistoryRepository;
    private final EventRepository eventRepository;

    @Override
    @Transactional
    public void execute(OrderCancelledEvent eventRequest) {
        log.info("Processando ORDER_CANCELLED para o evento: {}", eventRequest.getEventId());

        if (stockHistoryRepository.existsHistoryByEventId(eventRequest.getEventId())) {
            log.warn("Evento ORDER_CANCELLED duplicado ignorado: {}", eventRequest.getEventId());
            updateEventStatus(eventRequest.getEventId(), "PROCESSED", null);
            return;
        }

        List<StockHistory> stockHistory = stockHistoryRepository.getHistoryByAccountIdAndSku(
                eventRequest.getAccountId(),
                eventRequest.getSku()
        );

        boolean isOrderHasBeenCreated = StockHistory.isOrderHasBeenCreated(stockHistory, eventRequest.getExternalOrderId());

        if(!isOrderHasBeenCreated) {
            log.error("Validação de cancelamento falhou");
            updateEventStatus(eventRequest.getEventId(), "INCONSISTENCY", "Não foi encontrada uma ordem de compra para accountId, sku e externalOrderId");
            return;
        }

        boolean isOrderHasBeenCancelled = StockHistory.isOrderHasBeenCancelled(stockHistory, eventRequest.getExternalOrderId());

        if(isOrderHasBeenCancelled) {
            log.error("Validação de cancelamento falhou");
            updateEventStatus(eventRequest.getEventId(), "INCONSISTENCY", "Cancelamento duplicado para accountId, sku e externalOrderId");
            return;
        }

        Optional<Stock> stockOptional = stockRepository.findByAccountIdAndSku(eventRequest.getAccountId(), eventRequest.getSku());

        if (stockOptional.isEmpty()) {
            String message = "Estoque não encontrado para SKU: " + eventRequest.getSku();
            log.error(message);
            updateEventStatus(eventRequest.getEventId(), "INCONSISTENCY", message);
            return;
        }

        Stock stock = stockOptional.get();
        stock.increaseQuantity(eventRequest.getQuantity());
        stockRepository.save(stock);

        registerHistory(eventRequest);
        log.info("Cancelamento processado e estoque recomposto para SKU: {}", eventRequest.getSku());
        updateEventStatus(eventRequest.getEventId(), "PROCESSED", null);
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

    private void updateEventStatus(String eventId, String status, String inconsistency) {
        eventRepository.findById(UUID.fromString(eventId)).ifPresent(event -> {
            event.setStatus(status);
            event.setInconsistency(inconsistency);
            eventRepository.save(event);
        });
    }
}
