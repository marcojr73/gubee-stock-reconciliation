package com.api.application.dto;

import lombok.Getter;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Getter
public abstract class EventType {
    protected String eventId;
    protected String type;
    protected LocalDateTime occurredAt;
    protected String accountId;
    protected String sku;
}
