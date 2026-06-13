package com.api.adapter.outbound.repository;

import com.api.adapter.outbound.entity.StockEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SpringDataStockRepository extends JpaRepository<StockEntity, UUID> {
    Optional<StockEntity> findByAccountIdAndSku(String accountId, String sku);
}
