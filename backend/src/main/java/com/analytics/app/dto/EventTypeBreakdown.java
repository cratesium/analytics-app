package com.analytics.app.dto;

public class EventTypeBreakdown {
    private String eventType;
    private long count;

    public EventTypeBreakdown() {}

    public EventTypeBreakdown(String eventType, long count) {
        this.eventType = eventType;
        this.count = count;
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
}
