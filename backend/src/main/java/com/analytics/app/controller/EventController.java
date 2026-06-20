package com.analytics.app.controller;

import com.analytics.app.dto.EventRequest;
import com.analytics.app.dto.EventResponse;
import com.analytics.app.service.AnalyticsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final AnalyticsService analyticsService;

    public EventController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @PostMapping
    public ResponseEntity<EventResponse> ingestEvent(@Valid @RequestBody EventRequest request) {
        EventResponse response = analyticsService.ingestEvent(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
