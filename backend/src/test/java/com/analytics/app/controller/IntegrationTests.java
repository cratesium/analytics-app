package com.analytics.app.controller;

import com.analytics.app.dto.LoginRequest;
import com.analytics.app.dto.RegisterRequest;
import com.analytics.app.dto.EventRequest;
import com.analytics.app.entity.User;
import com.analytics.app.entity.Event;
import com.analytics.app.repository.UserRepository;
import com.analytics.app.repository.EventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class IntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private String userAToken;
    private String userBToken;
    private User userA;
    private User userB;

    @BeforeEach
    void setUp() throws Exception {
        eventRepository.deleteAll();
        userRepository.deleteAll();

        // Setup User A
        RegisterRequest regA = new RegisterRequest();
        regA.setEmail("usera@example.com");
        regA.setPassword("password123");
        regA.setName("User A");

        String responseA = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regA)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        userAToken = "Bearer " + objectMapper.readTree(responseA).get("token").asText();
        userA = userRepository.findByEmail("usera@example.com").orElseThrow();

        // Setup User B
        RegisterRequest regB = new RegisterRequest();
        regB.setEmail("userb@example.com");
        regB.setPassword("password123");
        regB.setName("User B");

        String responseB = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regB)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        userBToken = "Bearer " + objectMapper.readTree(responseB).get("token").asText();
        userB = userRepository.findByEmail("userb@example.com").orElseThrow();
    }

    @Test
    void register_DuplicateEmail_ReturnsConflict() throws Exception {
        RegisterRequest regDup = new RegisterRequest();
        regDup.setEmail("usera@example.com"); // Taken
        regDup.setPassword("password123");
        regDup.setName("Duplicate");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regDup)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode", is("USER_ALREADY_EXISTS")))
                .andExpect(jsonPath("$.message", containsString("User with email 'usera@example.com' already exists")));
    }

    @Test
    void login_Success() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("usera@example.com");
        req.setPassword("password123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.email", is("usera@example.com")))
                .andExpect(jsonPath("$.name", is("User A")));
    }

    @Test
    void login_WrongPassword_ReturnsUnauthorized() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("usera@example.com");
        req.setPassword("wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode", is("INVALID_CREDENTIALS")))
                .andExpect(jsonPath("$.message", is("Invalid email or password")));
    }

    @Test
    void accessingProtectedEndpoints_WithoutToken_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/analytics/summary"))
                .andExpect(status().isForbidden()); // Spring Security default without authorization header
    }

    @Test
    void accessingProtectedEndpoints_WithValidToken_ReturnsSuccess() throws Exception {
        mockMvc.perform(get("/api/analytics/summary")
                        .header("Authorization", userAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvents", is(0)));
    }

    @Test
    void eventIngestion_Success() throws Exception {
        EventRequest eventReq = new EventRequest();
        eventReq.setEventType("PAGE_VIEW");
        eventReq.setPage("/dashboard");
        eventReq.setMetadata(Map.of("session", "xyz"));

        mockMvc.perform(post("/api/events")
                        .header("Authorization", userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.eventType", is("PAGE_VIEW")))
                .andExpect(jsonPath("$.page", is("/dashboard")));

        // Verify Event actually linked to user A in DB
        List<Event> events = eventRepository.findByUser(userA);
        assertEquals(1, events.size());
        assertEquals("PAGE_VIEW", events.get(0).getEventType());
    }

    @Test
    void dataIsolation_UserA_CannotSee_UserB_Events() throws Exception {
        // User A logs 1 event
        EventRequest eventA = new EventRequest();
        eventA.setEventType("CLICK");
        eventA.setPage("/pageA");
        mockMvc.perform(post("/api/events")
                        .header("Authorization", userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventA)))
                .andExpect(status().isCreated());

        // User B logs 2 events
        EventRequest eventB = new EventRequest();
        eventB.setEventType("PAGE_VIEW");
        eventB.setPage("/pageB");
        mockMvc.perform(post("/api/events")
                        .header("Authorization", userBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventB)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/events")
                        .header("Authorization", userBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventB)))
                .andExpect(status().isCreated());

        // Query summary for User A
        mockMvc.perform(get("/api/analytics/summary")
                        .header("Authorization", userAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvents", is(1))) // Only User A's
                .andExpect(jsonPath("$.uniquePages", is(1)));

        // Query summary for User B
        mockMvc.perform(get("/api/analytics/summary")
                        .header("Authorization", userBToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvents", is(2))) // Only User B's
                .andExpect(jsonPath("$.uniquePages", is(1)));

        // Query list of events for User A
        mockMvc.perform(get("/api/analytics/events")
                        .header("Authorization", userAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].page", is("/pageA")));
    }
}
