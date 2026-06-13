package com.api.adapter.inbound.consumer;

import com.api.application.dto.*;
import com.api.application.port.inbound.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventConsumer {

    private final OrderCancelledUseCase orderCancelledUseCase;
    private final OrderCreatedUseCase orderCreatedUseCase;
    private final StockAdjustUseCase stockAdjustUseCase;
    private final StockSyncUseCase stockSyncUseCase;
    private final StockRestoredUseCase stockRestoredUseCase;

    @KafkaListener(topics = "${app.kafka.topic.order-created}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeOrderCreated(OrderCreatedEvent eventRequest) {
        log.info("Evento ORDER_CREATED recebido do Kafka: {}", eventRequest.getEventId());
        orderCreatedUseCase.execute(eventRequest);
    }

    @KafkaListener(topics = "${app.kafka.topic.order-cancelled}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeOrderCancelled(OrderCancelledEvent eventRequest) {
        log.info("Evento ORDER_CANCELLED recebido do Kafka: {}", eventRequest.getEventId());
        orderCancelledUseCase.execute(eventRequest);
    }

    @KafkaListener(topics = "${app.kafka.topic.stock-adjusted}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeStockAdjusted(StockAdjustedEvent eventRequest) {
        log.info("Evento STOCK_ADJUSTED recebido do Kafka: {}", eventRequest.getEventId());
        stockAdjustUseCase.execute(eventRequest);
    }

    @KafkaListener(topics = "${app.kafka.topic.stock-sync-sent}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeStockSyncSent(StockSyncEvent eventRequest) {
        log.info("Evento STOCK_SYNC_SENT recebido do Kafka: {}", eventRequest.getEventId());
        stockSyncUseCase.execute(eventRequest);
    }

    @KafkaListener(topics = "${app.kafka.topic.marketplace-stock-restored}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeMarketplaceStockRestored(StockRestoredEvent eventRequest) {
        log.info("Evento MARKETPLACE_STOCK_RESTORED recebido do Kafka: {}", eventRequest.getEventId());
        stockRestoredUseCase.execute(eventRequest);
    }
}
