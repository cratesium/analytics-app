package com.analytics.app.controller;

import com.analytics.app.dto.AnalyticsSummaryResponse;
import com.analytics.app.dto.EventResponse;
import com.analytics.app.dto.EventTypeBreakdown;
import com.analytics.app.dto.TimeSeriesData;
import com.analytics.app.dto.TopPageData;
import com.analytics.app.service.AnalyticsService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryResponse> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }

    @GetMapping("/top-pages")
    public ResponseEntity<List<TopPageData>> getTopPages() {
        return ResponseEntity.ok(analyticsService.getTopPages());
    }

    @GetMapping("/timeseries")
    public ResponseEntity<List<TimeSeriesData>> getTimeSeries(
            @RequestParam(value = "granularity", defaultValue = "day") String granularity) {
        return ResponseEntity.ok(analyticsService.getTimeSeries(granularity));
    }

    @GetMapping("/events")
    public ResponseEntity<Page<EventResponse>> getEvents(
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "page", required = false) String page,
            @RequestParam(value = "page_number", defaultValue = "0") int pageNumber,
            @RequestParam(value = "page_size", defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(analyticsService.getEvents(from, to, type, page, pageNumber, pageSize));
    }

    @GetMapping("/breakdown")
    public ResponseEntity<List<EventTypeBreakdown>> getBreakdown() {
        return ResponseEntity.ok(analyticsService.getEventTypeBreakdown());
    }

    @GetMapping("/recent")
    public ResponseEntity<List<EventResponse>> getRecentEvents() {
        return ResponseEntity.ok(analyticsService.getRecentEvents());
    }
}
