package com.api.domain.model;

import com.api.adapter.inbound.dto.EventRequest;
import com.api.application.dto.*;

import java.util.Map;
import java.util.function.Function;

public class Event {

    private static final Map<String, Function<EventRequest, EventType>> CREATORS = Map.of(
            "ORDER_CREATED", eventRequest -> new OrderCreatedEvent(
                    eventRequest.getEventId(),
                    eventRequest.getType(),
                    eventRequest.getOccurredAt(),
                    eventRequest.getMarketplace(),
                    eventRequest.getAccountId(),
                    eventRequest.getExternalOrderId(),
                    eventRequest.getSku(),
                    eventRequest.getQuantity()
            ),
            "ORDER_CANCELLED", eventRequest -> new OrderCancelledEvent(
                    eventRequest.getEventId(),
                    eventRequest.getType(),
                    eventRequest.getOccurredAt(),
                    eventRequest.getMarketplace(),
                    eventRequest.getAccountId(),
                    eventRequest.getExternalOrderId(),
                    eventRequest.getSku(),
                    eventRequest.getQuantity()
            ),
            "STOCK_ADJUSTED", eventRequest -> new StockAdjustedEvent(
                    eventRequest.getEventId(),
                    eventRequest.getType(),
                    eventRequest.getOccurredAt(),
                    eventRequest.getAccountId(),
                    eventRequest.getSku(),
                    eventRequest.getAvailable(),
                    eventRequest.getReason()
            ),
            "STOCK_SYNC_SENT", eventRequest -> new StockSyncSentEvent(
                    eventRequest.getEventId(),
                    eventRequest.getType(),
                    eventRequest.getOccurredAt(),
                    eventRequest.getMarketplace(),
                    eventRequest.getAccountId(),
                    eventRequest.getSku(),
                    eventRequest.getQuantitySent()
            ),
            "MARKETPLACE_STOCK_RESTORED", eventRequest -> new MarketplaceStockRestoredEvent(
                    eventRequest.getEventId(),
                    eventRequest.getType(),
                    eventRequest.getOccurredAt(),
                    eventRequest.getMarketplace(),
                    eventRequest.getAccountId(),
                    eventRequest.getExternalOrderId(),
                    eventRequest.getSku(),
                    eventRequest.getQuantity()
            )
    );

    private final Function<EventRequest, EventType> eventCreator;

    private Event(Function<EventRequest, EventType> eventCreator) {
        this.eventCreator = eventCreator;
    }

    public EventType createEvent(EventRequest eventRequest) {
        return eventCreator.apply(eventRequest);
    }

    public static Event fromString(String value) {
        Function<EventRequest, EventType> creator = CREATORS.get(value.toUpperCase());
        if (creator == null) {
            throw new IllegalArgumentException("No constant com.api.domain.model.Event." + value);
        }
        return new Event(creator);
    }
}
