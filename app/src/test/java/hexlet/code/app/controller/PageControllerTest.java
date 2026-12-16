package hexlet.code.app.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import hexlet.code.app.dto.booking.BookingCreateDTO;
import hexlet.code.app.dto.eventtype.EventTypeCreateDTO;
import hexlet.code.app.dto.eventtype.EventTypeDTO;
import hexlet.code.app.repository.BookingRepository;
import hexlet.code.app.repository.EventTypeRepository;
import hexlet.code.app.service.BookingService;
import hexlet.code.app.service.EventTypeService;
import hexlet.code.app.support.MutableClock;
import hexlet.code.app.support.TestClockConfig;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestClockConfig.class)
class PageControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EventTypeService eventTypeService;
    @Autowired
    private BookingService bookingService;
    @Autowired
    private EventTypeRepository eventTypeRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private MutableClock clock;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        eventTypeRepository.deleteAll();
        clock.reset();
    }

    @Test
    void showsEmptyHomePage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Календарь звонков")))
                .andExpect(content().string(containsString("Пока нет ни одного типа встречи")));
    }

    @Test
    void ownerCreatesEventTypeAndSeesIt() throws Exception {
        mockMvc.perform(get("/owner"))
                .andExpect(status().isOk())
                .andExpect(view().name("owner/index"))
                .andExpect(content().string(containsString("Кабинет владельца")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));

        mockMvc.perform(post("/owner/event-types")
                        .with(csrf())
                        .param("title", "Созвон")
                        .param("description", "Короткий созвон")
                        .param("durationMinutes", "30"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/owner"));

        assertThat(eventTypeRepository.count()).isEqualTo(1);

        mockMvc.perform(get("/owner"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Созвон")))
                .andExpect(content().string(containsString("Короткий созвон")))
                .andExpect(content().string(containsString("Предстоящие встречи")));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Созвон")))
                .andExpect(content().string(containsString("30 мин")));
    }

    @Test
    void ownerFormValidationAndCsrf() throws Exception {
        mockMvc.perform(post("/owner/event-types")
                        .param("title", "Без CSRF")
                        .param("durationMinutes", "30"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/owner/event-types")
                        .with(csrf())
                        .param("title", "")
                        .param("description", "Описание")
                        .param("durationMinutes", "45"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("owner/index"))
                .andExpect(content().string(containsString("Укажите название типа встречи")))
                .andExpect(content().string(containsString("Описание")))
                .andExpect(content().string(containsString("value=\"45\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));

        assertThat(eventTypeRepository.count()).isZero();
    }

    @Test
    void showsEventTypeCalendarWithSlots() throws Exception {
        EventTypeDTO type = createType("Консультация", 60);

        mockMvc.perform(get("/event-types/{id}", type.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("event-types/show"))
                .andExpect(content().string(containsString("Консультация")))
                .andExpect(content().string(containsString("Длительность: 60 мин")))
                .andExpect(content().string(containsString("17.12.2026")))
                .andExpect(content().string(containsString("09:00–10:00")))
                .andExpect(content().string(containsString("Выходной день")))
                .andExpect(content().string(containsString(
                        "/event-types/" + type.getId() + "/book?start=2026-12-17T06%3A00%3A00Z")));
    }

    @Test
    void guestSeesBookingFormAndBooksSlot() throws Exception {
        EventTypeDTO type = createType("Консультация", 60);

        mockMvc.perform(get("/event-types/{id}/book", type.getId())
                        .param("start", "2026-12-17T06:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(view().name("bookings/new"))
                .andExpect(content().string(containsString("Запись на встречу")))
                .andExpect(content().string(containsString("17.12.2026, 09:00–10:00")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("value=\"2026-12-17T06:00:00Z\"")));

        mockMvc.perform(post("/event-types/{id}/book", type.getId())
                        .with(csrf())
                        .param("start", "2026-12-17T06:00:00Z")
                        .param("guestName", "Анна")
                        .param("guestEmail", "anna@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/event-types/" + type.getId()));

        assertThat(bookingRepository.count()).isEqualTo(1);

        mockMvc.perform(get("/event-types/{id}/book", type.getId())
                        .param("start", "2026-12-17T06:00:00Z"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/event-types/" + type.getId()));

        mockMvc.perform(get("/owner"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Анна")))
                .andExpect(content().string(containsString("anna@example.com")));
    }

    @Test
    void bookingFormValidationAndOccupiedSlot() throws Exception {
        EventTypeDTO type = createType("Консультация", 60);

        mockMvc.perform(post("/event-types/{id}/book", type.getId())
                        .with(csrf())
                        .param("start", "2026-12-17T06:00:00Z")
                        .param("guestName", "Анна")
                        .param("guestEmail", "bad-email"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("bookings/new"))
                .andExpect(content().string(containsString("Укажите корректный email")))
                .andExpect(content().string(containsString("value=\"bad-email\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));

        assertThat(bookingRepository.count()).isZero();

        bookingService.book(type.getId(),
                new BookingCreateDTO(Instant.parse("2026-12-17T06:00:00Z"), "Пётр", "petr@example.com"));

        mockMvc.perform(post("/event-types/{id}/book", type.getId())
                        .with(csrf())
                        .param("start", "2026-12-17T06:00:00Z")
                        .param("guestName", "Анна")
                        .param("guestEmail", "anna@example.com"))
                .andExpect(status().isConflict())
                .andExpect(view().name("error/error"))
                .andExpect(content().string(containsString("Это время уже занято")));
    }

    @Test
    void showsNotFoundPage() throws Exception {
        mockMvc.perform(get("/event-types/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/error"))
                .andExpect(content().string(containsString("Ошибка 404")))
                .andExpect(content().string(containsString("Страница не найдена")))
                .andExpect(content().string(not(containsString("Exception"))));
    }

    private EventTypeDTO createType(String title, int durationMinutes) {
        return eventTypeService.create(new EventTypeCreateDTO(title, "Описание", durationMinutes));
    }
}
