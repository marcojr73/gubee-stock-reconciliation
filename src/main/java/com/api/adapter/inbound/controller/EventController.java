package com.api.adapter.inbound.controller;

import com.api.adapter.inbound.dto.EventRequest;
import com.api.adapter.inbound.dto.EventResponse;
import com.api.adapter.outbound.entity.EventEntity;
import com.api.application.port.inbound.GetInconsistentEventsUseCase;
import com.api.application.port.inbound.ProcessEventUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final ProcessEventUseCase processEventUseCase;
    private final GetInconsistentEventsUseCase getInconsistentEventsUseCase;

    @PostMapping
    public ResponseEntity<EventResponse> processEvent(
            @RequestBody @Valid EventRequest eventRequest
    ) {
        String eventId = processEventUseCase.execute(eventRequest);
        return ResponseEntity.ok(EventResponse.builder()
                .eventId(eventId)
                .status("PROCESSED")
                .message("Event received and scheduled for processing")
                .build());
    }

    @GetMapping("/inconsistencies")
    public ResponseEntity<List<EventEntity>> getInconsistentEvents() {
        return ResponseEntity.ok(getInconsistentEventsUseCase.execute());
    }
}
