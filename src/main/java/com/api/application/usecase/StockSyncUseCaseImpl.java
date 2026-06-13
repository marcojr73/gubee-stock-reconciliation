package com.api.application.usecase;

import com.api.application.dto.StockSyncEvent;
import com.api.application.port.inbound.StockSyncUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class StockSyncUseCaseImpl implements StockSyncUseCase {

    @Override
    public void execute(StockSyncEvent eventRequest) {
        log.info("Processando reconciliação de estoque para o evento: {}", eventRequest.getEventId());
    }
}
