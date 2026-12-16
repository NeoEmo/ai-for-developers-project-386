package hexlet.code.app.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.repository.BookingRepository;
import hexlet.code.app.repository.EventTypeRepository;
import hexlet.code.app.support.MutableClock;
import hexlet.code.app.support.TestClockConfig;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestClockConfig.class)
class BookingApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private EventTypeRepository eventTypeRepository;
    @Autowired
    private MutableClock clock;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        eventTypeRepository.deleteAll();
        clock.reset();
    }

    @Test
    void createsBookingAndRejectsOverlapButAllowsAdjacent() throws Exception {
        Long typeA = createType("Консультация", 60);
        Long typeB = createType("Другая встреча", 60);

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T06:00:00Z", "Иван", "ivan@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.eventTypeId").value(typeA))
                .andExpect(jsonPath("$.eventTypeTitle").value("Консультация"))
                .andExpect(jsonPath("$.start").value("2026-12-17T06:00:00Z"))
                .andExpect(jsonPath("$.end").value("2026-12-17T07:00:00Z"))
                .andExpect(jsonPath("$.guestName").value("Иван"))
                .andExpect(jsonPath("$.guestEmail").value("ivan@example.com"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-16T10:00:00Z"));

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T06:00:00Z", "Пётр", "petr@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T06:30:00Z", "Пётр", "petr@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T07:00:00Z", "Пётр", "petr@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.end").value("2026-12-17T08:00:00Z"));
    }

    @Test
    void validatesBookingRequests() throws Exception {
        Long typeId = createType("Консультация", 60);

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T06:15:00Z", "Иван", "ivan@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T14:30:00Z", "Иван", "ivan@example.com")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-19T06:00:00Z", "Иван", "ivan@example.com")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-16T06:00:00Z", "Иван", "ivan@example.com")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-31T06:00:00Z", "Иван", "ivan@example.com")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T06:00:00Z", " ", "ivan@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T06:00:00Z", "Иван", "not-an-email")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/event-types/{id}/bookings", 999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T06:00:00Z", "Иван", "ivan@example.com")))
                .andExpect(status().isNotFound());
    }

    @Test
    void upcomingBookingsSortedAndExcludeStarted() throws Exception {
        Long typeId = createType("Консультация", 60);

        mockMvc.perform(post("/api/event-types/{id}/bookings", typeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T06:00:00Z", "Иван", "ivan@example.com")))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/event-types/{id}/bookings", typeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("2026-12-17T07:00:00Z", "Пётр", "petr@example.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/bookings/upcoming"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].start").value("2026-12-17T06:00:00Z"))
                .andExpect(jsonPath("$[1].start").value("2026-12-17T07:00:00Z"));

        clock.setInstant(Instant.parse("2026-12-17T06:30:00Z"));

        mockMvc.perform(get("/api/bookings/upcoming"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].start").value("2026-12-17T07:00:00Z"))
                .andExpect(jsonPath("$[0].guestName").value("Пётр"));
    }

    private Long createType(String title, int durationMinutes) throws Exception {
        String response = mockMvc.perform(post("/api/event-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"%s","description":"Описание","durationMinutes":%d}
                                """.formatted(title, durationMinutes)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    private String bookingBody(String start, String guestName, String guestEmail) {
        return """
                {"start":"%s","guestName":"%s","guestEmail":"%s"}
                """.formatted(start, guestName, guestEmail);
    }
}
