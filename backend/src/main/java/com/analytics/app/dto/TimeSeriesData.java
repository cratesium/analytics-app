package com.analytics.app.dto;

public class TimeSeriesData {
    private String timestamp;
    private long count;

    public TimeSeriesData() {}

    public TimeSeriesData(String timestamp, long count) {
        this.timestamp = timestamp;
        this.count = count;
    }

    public static TimeSeriesDataBuilder builder() {
        return new TimeSeriesDataBuilder();
    }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }

    public static class TimeSeriesDataBuilder {
        private String timestamp;
        private long count;

        public TimeSeriesDataBuilder timestamp(String timestamp) { this.timestamp = timestamp; return this; }
        public TimeSeriesDataBuilder count(long count) { this.count = count; return this; }

        public TimeSeriesData build() {
            return new TimeSeriesData(timestamp, count);
        }
    }
}
