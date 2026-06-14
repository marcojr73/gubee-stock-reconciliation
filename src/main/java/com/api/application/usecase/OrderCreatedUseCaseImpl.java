package com.api.application.usecase;

import com.api.application.dto.OrderCreatedEvent;
import com.api.application.port.inbound.OrderCreatedUseCase;
import com.api.application.port.outbound.EventRepository;
import com.api.application.port.outbound.StockHistoryRepository;
import com.api.application.port.outbound.StockRepository;
import com.api.domain.exception.InvalidStockException;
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
public class OrderCreatedUseCaseImpl implements OrderCreatedUseCase {

    private final StockRepository stockRepository;
    private final StockHistoryRepository stockHistoryRepository;
    private final EventRepository eventRepository;

    @Override
    @Transactional
    public void execute(OrderCreatedEvent eventRequest) {
        log.info("Processando ORDER_CREATED para o evento: {}", eventRequest.getEventId());

        if (stockHistoryRepository.existsHistoryByEventId(eventRequest.getEventId())) {
            log.warn("Evento ORDER_CREATED duplicado ignorado: {}", eventRequest.getEventId());
            updateEventStatus(eventRequest.getEventId(), "PROCESSED", null);
            return;
        }

        List<StockHistory> stockHistory = stockHistoryRepository.getHistoryByAccountIdAndSku(
                eventRequest.getAccountId(),
                eventRequest.getSku()
        );

        boolean isOrderHasBeenCreated = StockHistory.isOrderHasBeenCreated(stockHistory, eventRequest.getExternalOrderId());

        if(isOrderHasBeenCreated) {
            log.error("Validação de criação falhou");
            updateEventStatus(eventRequest.getEventId(), "INCONSISTENCY", "Já existe uma ordem de compra para accountId, sku e externalOrderId");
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

        try {
            stock.decreaseQuantity(eventRequest.getQuantity());
        } catch (Exception e) {
            log.error("Erro ao diminuir quantidade: {}", e.getMessage());
            updateEventStatus(eventRequest.getEventId(), "INCONSISTENCY", e.getMessage());
            return;
        }

        stockRepository.save(stock);

        stockHistoryRepository.saveHistory(
                eventRequest.getEventId(),
                eventRequest.getAccountId(),
                eventRequest.getSku(),
                eventRequest.getQuantity(),
                "ORDER_CREATED",
                eventRequest.getExternalOrderId()
        );

        Optional<Stock> stockUpdated = stockRepository.findByAccountIdAndSku(eventRequest.getAccountId(), eventRequest.getSku());

        if (stockUpdated.isPresent() && stockUpdated.get().getQuantity() < 0) {
            throw new InvalidStockException("Estoque insuficiente para SKU: " + eventRequest.getSku());
        }

        log.info("Pedido processado com sucesso e estoque atualizado para SKU: {}", eventRequest.getSku());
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
