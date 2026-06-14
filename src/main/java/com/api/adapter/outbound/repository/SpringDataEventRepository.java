package com.api.adapter.outbound.repository;

import com.api.adapter.outbound.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SpringDataEventRepository extends JpaRepository<EventEntity, UUID> {
    List<EventEntity> findByStatus(String status);
}
