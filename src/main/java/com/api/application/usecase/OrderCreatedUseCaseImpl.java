package com.api.application.usecase;
import com.api.application.dto.OrderCreatedEvent;
import com.api.application.port.inbound.OrderCreatedUseCase;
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
public class OrderCreatedUseCaseImpl implements OrderCreatedUseCase {

    private final StockRepository stockRepository;
    private final StockHistoryRepository stockHistoryRepository;

    @Override
    @Transactional
    public void execute(OrderCreatedEvent eventRequest) {
        log.info("Processando ORDER_CREATED para o evento: {}", eventRequest.getEventId());

        if (stockHistoryRepository.existsHistoryByEventId(eventRequest.getEventId())) {
            log.warn("Evento ORDER_CREATED duplicado ignorado: {}", eventRequest.getEventId());
            return;
        }

        Stock stock = stockRepository.findByAccountIdAndSku(eventRequest.getAccountId(), eventRequest.getSku())
                .orElseThrow(() -> new StockNotFoundException("Estoque não encontrado para SKU: " + eventRequest.getSku()));

        stock.decreaseQuantity(eventRequest.getQuantity());
        stockRepository.save(stock);

        stockHistoryRepository.saveHistory(
                eventRequest.getEventId(),
                eventRequest.getAccountId(),
                eventRequest.getSku(),
                eventRequest.getQuantity(),
                "ORDER_CREATED",
                eventRequest.getExternalOrderId()
        );

        log.info("Pedido processado com sucesso e estoque atualizado para SKU: {}", eventRequest.getSku());
    }
}
