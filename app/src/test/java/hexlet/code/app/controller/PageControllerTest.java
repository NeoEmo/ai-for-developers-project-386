package hexlet.code.app.controller;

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
import org.assertj.core.api.Assertions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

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
		mockMvc
			.perform(MockMvcRequestBuilders.get("/"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("index"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Календарь звонков")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Пока нет ни одного типа встречи"))
		 );
	}

	@Test
	void ownerCreatesEventTypeAndSeesIt() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders.get("/owner"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("owner/index"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Кабинет владельца")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("name=\"_csrf\"")));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/owner/event-types")
		  .with(SecurityMockMvcRequestPostProcessors.csrf())
		  .param("title", "Созвон")
		  .param("description", "Короткий созвон")
		  .param("durationMinutes", "30")
		 )
		 .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
		 .andExpect(MockMvcResultMatchers.redirectedUrl("/owner"));

		Assertions.assertThat(eventTypeRepository.count()).isEqualTo(1);

		mockMvc
			.perform(MockMvcRequestBuilders.get("/owner"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Созвон")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Короткий созвон")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Предстоящие встречи")));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Созвон")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("30 мин")));
	}

	@Test
	void ownerFormValidationAndCsrf() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/owner/event-types")
		  .param("title", "Без CSRF")
		  .param("durationMinutes", "30")
		 )
		 .andExpect(MockMvcResultMatchers.status().isForbidden());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/owner/event-types")
		  .with(SecurityMockMvcRequestPostProcessors.csrf())
		  .param("title", "")
		  .param("description", "Описание")
		  .param("durationMinutes", "45")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.view().name("owner/index"))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Укажите название типа встречи"))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Описание")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("value=\"45\"")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("name=\"_csrf\"")));

		Assertions.assertThat(eventTypeRepository.count()).isZero();
	}

	@Test
	void showsEventTypeCalendarWithSlots() throws Exception {
		EventTypeDTO type = createType("Консультация", 60);

		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}", type.getId()))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("event-types/show"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Консультация")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Длительность: 60 мин")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("17.12.2026")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("09:00–10:00")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Выходной день")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString(
				  "/event-types/" + type.getId() + "/book?start=2026-12-17T06%3A00%3A00Z"
		  ))
		 );
	}

	@Test
	void guestSeesBookingFormAndBooksSlot() throws Exception {
		EventTypeDTO type = createType("Консультация", 60);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}/book", type.getId())
		  .param("start", "2026-12-17T06:00:00Z")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("bookings/new"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Запись на встречу")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("17.12.2026, 09:00–10:00")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("name=\"_csrf\"")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("value=\"2026-12-17T06:00:00Z\""))
		 );

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/event-types/{id}/book", type.getId())
		  .with(SecurityMockMvcRequestPostProcessors.csrf())
		  .param("start", "2026-12-17T06:00:00Z")
		  .param("guestName", "Анна")
		  .param("guestEmail", "anna@example.com")
		 )
		 .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
		 .andExpect(MockMvcResultMatchers.redirectedUrl("/event-types/" + type.getId()));

		Assertions.assertThat(bookingRepository.count()).isEqualTo(1);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}/book", type.getId())
		  .param("start", "2026-12-17T06:00:00Z")
		 )
		 .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
		 .andExpect(MockMvcResultMatchers.redirectedUrl("/event-types/" + type.getId()));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/owner"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Анна")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("anna@example.com")));
	}

	@Test
	void bookingFormValidationAndOccupiedSlot() throws Exception {
		EventTypeDTO type = createType("Консультация", 60);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/event-types/{id}/book", type.getId())
		  .with(SecurityMockMvcRequestPostProcessors.csrf())
		  .param("start", "2026-12-17T06:00:00Z")
		  .param("guestName", "Анна")
		  .param("guestEmail", "bad-email")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.view().name("bookings/new"))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Укажите корректный email"))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("value=\"bad-email\"")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("name=\"_csrf\"")));

		Assertions.assertThat(bookingRepository.count()).isZero();

		bookingService.book(
				type.getId(),
				new BookingCreateDTO(Instant.parse("2026-12-17T06:00:00Z"), "Пётр", "petr@example.com")
		);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/event-types/{id}/book", type.getId())
		  .with(SecurityMockMvcRequestPostProcessors.csrf())
		  .param("start", "2026-12-17T06:00:00Z")
		  .param("guestName", "Анна")
		  .param("guestEmail", "anna@example.com")
		 )
		 .andExpect(MockMvcResultMatchers.status().isConflict())
		 .andExpect(MockMvcResultMatchers.view().name("error/error"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Это время уже занято")));
	}

	@Test
	void showsNotFoundPage() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}", 999))
		 .andExpect(MockMvcResultMatchers.status().isNotFound())
		 .andExpect(MockMvcResultMatchers.view().name("error/error"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Ошибка 404")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Страница не найдена")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.not(Matchers.containsString("Exception"))));
	}

	private EventTypeDTO createType(String title, int durationMinutes) {
		return eventTypeService.create(new EventTypeCreateDTO(title, "Описание", durationMinutes));
	}
}
