package com.analytics.app.service;

import com.analytics.app.dto.*;
import com.analytics.app.entity.Event;
import com.analytics.app.entity.User;
import com.analytics.app.exception.ResourceNotFoundException;
import com.analytics.app.repository.EventRepository;
import com.analytics.app.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.criteria.Predicate;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsService.class);

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public AnalyticsService(EventRepository eventRepository, UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    @Transactional
    public EventResponse ingestEvent(EventRequest request) {
        User user = getCurrentUser();
        log.info("Ingesting event type: {}, page: {} for user ID: {}", request.getEventType(), request.getPage(), user.getId());

        LocalDateTime timestamp = request.getTimestamp() != null ? request.getTimestamp() : LocalDateTime.now();

        Event event = Event.builder()
                .user(user)
                .eventType(request.getEventType())
                .page(request.getPage())
                .metadata(request.getMetadata())
                .timestamp(timestamp)
                .build();

        event = eventRepository.save(event);
        log.info("Event ingested successfully with ID: {} for user ID: {}", event.getId(), user.getId());

        return EventResponse.builder()
                .id(event.getId())
                .eventType(event.getEventType())
                .page(event.getPage())
                .metadata(event.getMetadata())
                .timestamp(event.getTimestamp())
                .build();
    }

    public AnalyticsSummaryResponse getSummary() {
        User user = getCurrentUser();
        log.info("Retrieving summary stats for user ID: {}", user.getId());

        LocalDateTime startOfToday = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime startOfWeek = LocalDateTime.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).with(LocalTime.MIN);

        long totalEvents = eventRepository.countByUser(user);
        long uniquePages = eventRepository.countUniquePagesByUser(user);
        long eventsToday = eventRepository.countByUserAndTimestampGreaterThanEqual(user, startOfToday);
        long eventsThisWeek = eventRepository.countByUserAndTimestampGreaterThanEqual(user, startOfWeek);

        return AnalyticsSummaryResponse.builder()
                .totalEvents(totalEvents)
                .uniquePages(uniquePages)
                .eventsToday(eventsToday)
                .eventsThisWeek(eventsThisWeek)
                .build();
    }

    public List<TopPageData> getTopPages() {
        User user = getCurrentUser();
        log.info("Retrieving top pages for user ID: {}", user.getId());

        List<Object[]> results = eventRepository.findTopPagesByUser(user, PageRequest.of(0, 10));

        return results.stream()
                .map(row -> TopPageData.builder()
                        .page((String) row[0])
                        .visits((Long) row[1])
                        .build())
                .collect(Collectors.toList());
    }

    public List<TimeSeriesData> getTimeSeries(String granularity) {
        User user = getCurrentUser();
        log.info("Retrieving timeseries for user ID: {}, granularity: {}", user.getId(), granularity);

        List<Event> events = eventRepository.findByUser(user);

        DateTimeFormatter formatter;
        if ("hour".equalsIgnoreCase(granularity)) {
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00");
        } else {
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        }

        Map<String, Long> grouped = events.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getTimestamp().format(formatter),
                        TreeMap::new,
                        Collectors.counting()
                ));

        return grouped.entrySet().stream()
                .map(entry -> TimeSeriesData.builder()
                        .timestamp(entry.getKey())
                        .count(entry.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    public Page<EventResponse> getEvents(LocalDateTime from, LocalDateTime to, String type, String page, int pageNumber, int pageSize) {
        User user = getCurrentUser();
        log.info("Querying events for user ID: {} with filters [from={}, to={}, type={}, page={}], pageNumber={}, pageSize={}",
                user.getId(), from, to, type, page, pageNumber, pageSize);

        Specification<Event> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("user"), user));

            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("timestamp"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("timestamp"), to));
            }
            if (type != null && !type.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("eventType"), type));
            }
            if (page != null && !page.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("page"), page));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("timestamp").descending());
        Page<Event> eventPage = eventRepository.findAll(spec, pageable);

        return eventPage.map(event -> EventResponse.builder()
                .id(event.getId())
                .eventType(event.getEventType())
                .page(event.getPage())
                .metadata(event.getMetadata())
                .timestamp(event.getTimestamp())
                .build());
    }

    public List<EventTypeBreakdown> getEventTypeBreakdown() {
        User user = getCurrentUser();
        log.info("Retrieving event type breakdown for user ID: {}", user.getId());

        return eventRepository.countByEventTypeForUser(user).stream()
                .map(row -> new EventTypeBreakdown((String) row[0], (Long) row[1]))
                .collect(Collectors.toList());
    }

    public List<EventResponse> getRecentEvents() {
        User user = getCurrentUser();
        log.info("Retrieving recent events for user ID: {}", user.getId());

        return eventRepository.findTop20ByUserOrderByTimestampDesc(user).stream()
                .map(event -> EventResponse.builder()
                        .id(event.getId())
                        .eventType(event.getEventType())
                        .page(event.getPage())
                        .metadata(event.getMetadata())
                        .timestamp(event.getTimestamp())
                        .build())
                .collect(Collectors.toList());
    }
}
