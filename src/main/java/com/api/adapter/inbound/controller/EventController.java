package com.api.adapter.inbound.controller;

import com.api.adapter.inbound.dto.EventRequest;
import com.api.adapter.inbound.dto.EventResponse;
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

    @PostMapping
    public ResponseEntity<EventResponse> processEvent(
            @RequestBody @Valid EventRequest eventRequest
    ) {
        processEventUseCase.execute(eventRequest);
        return ResponseEntity.ok(EventResponse.builder()
                .eventId(eventRequest.getEventId())
                .status("PROCESSED")
                .message("Event received and scheduled for processing")
                .build());
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> getEvents(
            @RequestParam(name = "status", required = false)
            String status
    ) {
        return ResponseEntity.ok(List.of());
    }
}
