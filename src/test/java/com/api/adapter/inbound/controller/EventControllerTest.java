package com.api.adapter.inbound.controller;

import com.api.adapter.inbound.exception.GlobalExceptionHandler;
import com.api.adapter.inbound.dto.EventRequest;
import com.api.application.port.inbound.ProcessEventUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.ZonedDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = EventController.class)
@Import(GlobalExceptionHandler.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProcessEventUseCase processEventUseCase;

    @Test
    void shouldProcessEventSuccessfully() throws Exception {
        EventRequest eventRequest = EventRequest.builder()
                .eventId("evt-003")
                .type("STOCK_ADJUSTED")
                .occurredAt(ZonedDateTime.parse("2026-05-28T10:10:00Z"))
                .accountId("account-001")
                .sku("ABC-123")
                .available(10)
                .build();

        mockMvc.perform(post("/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value("evt-003"))
                .andExpect(jsonPath("$.status").value("PROCESSED"));

        verify(processEventUseCase).execute(any(EventRequest.class));
    }

    @Test
    void shouldFailWhenTypeIsInvalid() throws Exception {
        EventRequest eventRequest = EventRequest.builder()
                .eventId("evt-003")
                .type("INVALID_TYPE")
                .occurredAt(ZonedDateTime.now())
                .accountId("account-001")
                .sku("ABC-123")
                .build();

        doThrow(new IllegalArgumentException("No constant com.api.domain.model.Event.INVALID_TYPE"))
                .when(processEventUseCase).execute(any(EventRequest.class));

        mockMvc.perform(post("/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tipo de evento desconhecido"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
