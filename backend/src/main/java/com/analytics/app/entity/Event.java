package com.analytics.app.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(nullable = false)
    private String page;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, Object> metadata;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public Event() {}

    public Event(Long id, User user, String eventType, String page, Map<String, Object> metadata, LocalDateTime timestamp) {
        this.id = id;
        this.user = user;
        this.eventType = eventType;
        this.page = page;
        this.metadata = metadata;
        this.timestamp = timestamp;
    }

    public static EventBuilder builder() {
        return new EventBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getPage() { return page; }
    public void setPage(String page) { this.page = page; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public static class EventBuilder {
        private Long id;
        private User user;
        private String eventType;
        private String page;
        private Map<String, Object> metadata;
        private LocalDateTime timestamp;

        public EventBuilder id(Long id) { this.id = id; return this; }
        public EventBuilder user(User user) { this.user = user; return this; }
        public EventBuilder eventType(String eventType) { this.eventType = eventType; return this; }
        public EventBuilder page(String page) { this.page = page; return this; }
        public EventBuilder metadata(Map<String, Object> metadata) { this.metadata = metadata; return this; }
        public EventBuilder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }

        public Event build() {
            return new Event(id, user, eventType, page, metadata, timestamp);
        }
    }
}
