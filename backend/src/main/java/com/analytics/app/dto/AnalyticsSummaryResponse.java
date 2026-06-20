package com.analytics.app.dto;

public class AnalyticsSummaryResponse {
    private long totalEvents;
    private long uniquePages;
    private long eventsToday;
    private long eventsThisWeek;

    public AnalyticsSummaryResponse() {}

    public AnalyticsSummaryResponse(long totalEvents, long uniquePages, long eventsToday, long eventsThisWeek) {
        this.totalEvents = totalEvents;
        this.uniquePages = uniquePages;
        this.eventsToday = eventsToday;
        this.eventsThisWeek = eventsThisWeek;
    }

    public static AnalyticsSummaryResponseBuilder builder() {
        return new AnalyticsSummaryResponseBuilder();
    }

    public long getTotalEvents() { return totalEvents; }
    public void setTotalEvents(long totalEvents) { this.totalEvents = totalEvents; }
    public long getUniquePages() { return uniquePages; }
    public void setUniquePages(long uniquePages) { this.uniquePages = uniquePages; }
    public long getEventsToday() { return eventsToday; }
    public void setEventsToday(long eventsToday) { this.eventsToday = eventsToday; }
    public long getEventsThisWeek() { return eventsThisWeek; }
    public void setEventsThisWeek(long eventsThisWeek) { this.eventsThisWeek = eventsThisWeek; }

    public static class AnalyticsSummaryResponseBuilder {
        private long totalEvents;
        private long uniquePages;
        private long eventsToday;
        private long eventsThisWeek;

        public AnalyticsSummaryResponseBuilder totalEvents(long totalEvents) { this.totalEvents = totalEvents; return this; }
        public AnalyticsSummaryResponseBuilder uniquePages(long uniquePages) { this.uniquePages = uniquePages; return this; }
        public AnalyticsSummaryResponseBuilder eventsToday(long eventsToday) { this.eventsToday = eventsToday; return this; }
        public AnalyticsSummaryResponseBuilder eventsThisWeek(long eventsThisWeek) { this.eventsThisWeek = eventsThisWeek; return this; }

        public AnalyticsSummaryResponse build() {
            return new AnalyticsSummaryResponse(totalEvents, uniquePages, eventsToday, eventsThisWeek);
        }
    }
}
