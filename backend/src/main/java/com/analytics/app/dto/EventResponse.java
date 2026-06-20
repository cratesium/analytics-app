package com.analytics.app.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class EventResponse {
    private Long id;
    private String eventType;
    private String page;
    private Map<String, Object> metadata;
    private LocalDateTime timestamp;

    public EventResponse() {}

    public EventResponse(Long id, String eventType, String page, Map<String, Object> metadata, LocalDateTime timestamp) {
        this.id = id;
        this.eventType = eventType;
        this.page = page;
        this.metadata = metadata;
        this.timestamp = timestamp;
    }

    public static EventResponseBuilder builder() {
        return new EventResponseBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getPage() { return page; }
    public void setPage(String page) { this.page = page; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public static class EventResponseBuilder {
        private Long id;
        private String eventType;
        private String page;
        private Map<String, Object> metadata;
        private LocalDateTime timestamp;

        public EventResponseBuilder id(Long id) { this.id = id; return this; }
        public EventResponseBuilder eventType(String eventType) { this.eventType = eventType; return this; }
        public EventResponseBuilder page(String page) { this.page = page; return this; }
        public EventResponseBuilder metadata(Map<String, Object> metadata) { this.metadata = metadata; return this; }
        public EventResponseBuilder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }

        public EventResponse build() {
            return new EventResponse(id, eventType, page, metadata, timestamp);
        }
    }
}
