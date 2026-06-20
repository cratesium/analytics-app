package com.analytics.app.dto;

public class TopPageData {
    private String page;
    private long visits;

    public TopPageData() {}

    public TopPageData(String page, long visits) {
        this.page = page;
        this.visits = visits;
    }

    public static TopPageDataBuilder builder() {
        return new TopPageDataBuilder();
    }

    public String getPage() { return page; }
    public void setPage(String page) { this.page = page; }
    public long getVisits() { return visits; }
    public void setVisits(long visits) { this.visits = visits; }

    public static class TopPageDataBuilder {
        private String page;
        private long visits;

        public TopPageDataBuilder page(String page) { this.page = page; return this; }
        public TopPageDataBuilder visits(long visits) { this.visits = visits; return this; }

        public TopPageData build() {
            return new TopPageData(page, visits);
        }
    }
}
