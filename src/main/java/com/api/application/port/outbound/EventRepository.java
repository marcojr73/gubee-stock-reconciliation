package com.api.application.port.outbound;

import com.api.adapter.outbound.entity.EventEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepository {
    void save(EventEntity eventEntity);
    Optional<EventEntity> findById(UUID id);
    List<EventEntity> findByStatus(String status);
}
