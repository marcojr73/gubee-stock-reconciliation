package com.api.adapter.outbound.repository;

import com.api.adapter.outbound.entity.EventEntity;
import com.api.application.port.outbound.EventRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class JpaEventRepository implements EventRepository {

    private final SpringDataEventRepository repository;

    public JpaEventRepository(SpringDataEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(EventEntity eventEntity) {
        repository.save(eventEntity);
    }

    @Override
    public Optional<EventEntity> findById(UUID id) {
        return repository.findById(id);
    }

    @Override
    public List<EventEntity> findByStatus(String status) {
        return repository.findByStatus(status);
    }
}
