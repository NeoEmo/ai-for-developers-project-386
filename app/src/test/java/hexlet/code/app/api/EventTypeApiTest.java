package hexlet.code.app.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.repository.BookingRepository;
import hexlet.code.app.repository.EventTypeRepository;
import hexlet.code.app.support.MutableClock;
import hexlet.code.app.support.TestClockConfig;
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
class EventTypeApiTest {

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
    void createsReadsAndListsEventTypes() throws Exception {
        String response = mockMvc.perform(post("/api/event-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Консультация","description":"Описание","durationMinutes":60}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Консультация"))
                .andExpect(jsonPath("$.description").value("Описание"))
                .andExpect(jsonPath("$.durationMinutes").value(60))
                .andExpect(jsonPath("$.createdAt").value("2026-12-16T10:00:00Z"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = ((Number) JsonPath.read(response, "$.id")).longValue();

        mockMvc.perform(get("/api/event-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].title").value("Консультация"));

        mockMvc.perform(get("/api/event-types/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.durationMinutes").value(60));
    }

    @Test
    void validatesCreateRequest() throws Exception {
        mockMvc.perform(post("/api/event-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Встреча","durationMinutes":45}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(post("/api/event-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","durationMinutes":15}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некорректные данные запроса"))
                .andExpect(jsonPath("$.details").isArray());

        mockMvc.perform(post("/api/event-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некорректный запрос"));
    }

    @Test
    void returnsNotFoundForUnknownEventType() throws Exception {
        mockMvc.perform(get("/api/event-types/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(get("/api/event-types/{id}/slots", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void returnsSlotsForBookingWindow() throws Exception {
        String response = mockMvc.perform(post("/api/event-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Часовая встреча","description":"","durationMinutes":60}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Long id = ((Number) JsonPath.read(response, "$.id")).longValue();

        String slotsResponse = mockMvc.perform(get("/api/event-types/{id}/slots", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventTypeId").value(id))
                .andExpect(jsonPath("$.timezone").value("Europe/Moscow"))
                .andExpect(jsonPath("$.windowStart").value("2026-12-17"))
                .andExpect(jsonPath("$.windowEnd").value("2026-12-31"))
                .andExpect(jsonPath("$.stepMinutes").value(30))
                .andExpect(jsonPath("$.days.length()").value(14))
                .andExpect(jsonPath("$.days[0].date").value("2026-12-17"))
                .andExpect(jsonPath("$.days[0].slots.length()").value(17))
                .andExpect(jsonPath("$.days[0].slots[0].start").value("2026-12-17T06:00:00Z"))
                .andExpect(jsonPath("$.days[0].slots[0].end").value("2026-12-17T07:00:00Z"))
                .andExpect(jsonPath("$.days[2].date").value("2026-12-19"))
                .andExpect(jsonPath("$.days[2].slots").isEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(slotsResponse).contains("\"days\"");
    }
}
