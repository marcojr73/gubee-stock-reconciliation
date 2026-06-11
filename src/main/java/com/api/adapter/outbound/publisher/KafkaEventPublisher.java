package com.api.adapter.outbound.publisher;

import com.api.application.port.outbound.EventPublisher;
import com.api.application.dto.EventType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class KafkaEventPublisher implements EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final Map<String, String> eventTypeToTopic;

    public KafkaEventPublisher(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topic.order-created}") String orderCreatedTopic,
            @Value("${app.kafka.topic.order-cancelled}") String orderCancelledTopic,
            @Value("${app.kafka.topic.stock-adjusted}") String stockAdjustedTopic,
            @Value("${app.kafka.topic.stock-sync-sent}") String stockSyncSentTopic,
            @Value("${app.kafka.topic.marketplace-stock-restored}") String marketplaceStockRestored
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.eventTypeToTopic = Map.of(
                "ORDER_CREATED", orderCreatedTopic,
                "ORDER_CANCELLED", orderCancelledTopic,
                "STOCK_ADJUSTED", stockAdjustedTopic,
                "STOCK_SYNC_SENT", stockSyncSentTopic,
                "MARKETPLACE_STOCK_RESTORED", marketplaceStockRestored
        );
    }

    @Override
    public void publish(EventType event) {
        String targetTopic = getTopicByEventType(event.getType());
        log.info("Publicando evento no Kafka - Topic: {}, EventId: {}", targetTopic, event.getEventId());
        try {
            kafkaTemplate.send(targetTopic, event.getAccountId(), event);
        } catch (Exception e) {
            log.error("Erro ao publicar evento no Kafka: {}", event.getEventId(), e);
            throw new RuntimeException("Falha ao publicar evento no Kafka", e);
        }
    }

    private String getTopicByEventType(String eventType) {
        String topic = eventTypeToTopic.get(eventType);
        if (topic == null) {
            throw new IllegalArgumentException("Tipo de evento desconhecido para publicação: " + eventType);
        }
        return topic;
    }
}
