package com.api.application.port.inbound;

import com.api.adapter.outbound.entity.EventEntity;

import java.util.List;

public interface GetInconsistentEventsUseCase {
    List<EventEntity> execute();
}
