package com.api.application.usecase;

import com.api.adapter.inbound.dto.EventRequest;
import com.api.application.port.inbound.OrderCancelledUseCase;
import com.api.application.port.inbound.StockRestoredUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class StockRestoredUseCaseImpl implements StockRestoredUseCase {

    @Override
    public void execute(EventRequest eventRequest) {
        log.info("Processando reconciliação de estoque para o evento: {}", eventRequest.getEventId());
        // A lógica de negócio para atualizar o domínio Stock seria implementada aqui
    }
}
