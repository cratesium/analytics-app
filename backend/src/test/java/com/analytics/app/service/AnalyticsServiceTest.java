package com.analytics.app.service;

import com.analytics.app.dto.*;
import com.analytics.app.entity.Event;
import com.analytics.app.entity.User;
import com.analytics.app.repository.EventRepository;
import com.analytics.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AnalyticsServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    private User mockUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        mockUser = User.builder()
                .id(1L)
                .email("user@example.com")
                .name("John Doe")
                .build();

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.getName()).thenReturn("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(mockUser));
    }

    @Test
    void ingestEvent_Success() {
        EventRequest request = new EventRequest();
        request.setEventType("PAGE_VIEW");
        request.setPage("/home");
        request.setMetadata(Map.of("browser", "Chrome"));

        Event savedEvent = Event.builder()
                .id(100L)
                .user(mockUser)
                .eventType("PAGE_VIEW")
                .page("/home")
                .metadata(request.getMetadata())
                .timestamp(LocalDateTime.now())
                .build();

        when(eventRepository.save(any(Event.class))).thenReturn(savedEvent);

        EventResponse response = analyticsService.ingestEvent(request);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("PAGE_VIEW", response.getEventType());
        assertEquals("/home", response.getPage());
        assertEquals("Chrome", response.getMetadata().get("browser"));

        verify(eventRepository, times(1)).save(any(Event.class));
    }

    @Test
    void getSummary_Success() {
        when(eventRepository.countByUser(mockUser)).thenReturn(50L);
        when(eventRepository.countUniquePagesByUser(mockUser)).thenReturn(5L);
        when(eventRepository.countByUserAndTimestampGreaterThanEqual(eq(mockUser), any(LocalDateTime.class))).thenReturn(10L);

        AnalyticsSummaryResponse response = analyticsService.getSummary();

        assertNotNull(response);
        assertEquals(50L, response.getTotalEvents());
        assertEquals(5L, response.getUniquePages());
        assertEquals(10L, response.getEventsToday());
        assertEquals(10L, response.getEventsThisWeek());
    }

    @Test
    void getTopPages_Success() {
        List<Object[]> queryResults = new ArrayList<>();
        queryResults.add(new Object[]{"/home", 25L});
        queryResults.add(new Object[]{"/login", 10L});

        when(eventRepository.findTopPagesByUser(eq(mockUser), any())).thenReturn(queryResults);

        List<TopPageData> topPages = analyticsService.getTopPages();

        assertEquals(2, topPages.size());
        assertEquals("/home", topPages.get(0).getPage());
        assertEquals(25L, topPages.get(0).getVisits());
    }

    @Test
    void getTimeSeries_DayGranularity() {
        LocalDateTime baseTime = LocalDateTime.of(2026, 6, 19, 10, 0);
        List<Event> mockEvents = Arrays.asList(
                Event.builder().timestamp(baseTime).build(),
                Event.builder().timestamp(baseTime.plusHours(1)).build(),
                Event.builder().timestamp(baseTime.plusDays(1)).build()
        );

        when(eventRepository.findByUser(mockUser)).thenReturn(mockEvents);

        List<TimeSeriesData> timeseries = analyticsService.getTimeSeries("day");

        assertEquals(2, timeseries.size());
        assertEquals("2026-06-19", timeseries.get(0).getTimestamp());
        assertEquals(2, timeseries.get(0).getCount());
        assertEquals("2026-06-20", timeseries.get(1).getTimestamp());
        assertEquals(1, timeseries.get(1).getCount());
    }
}
