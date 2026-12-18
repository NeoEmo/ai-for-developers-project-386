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
	private static final String START = "2026-12-17T06:00:00Z";
	private static final String START_ENCODED = "2026-12-17T06%3A00%3A00Z";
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
	void showsLandingAndEventTypeSelection() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders.get("/"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("index"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Calendar")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Что доступно прямо сейчас"))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("href=\"/event-types\"")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("cta-book")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("cta-arrow")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("logo-link")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("logo-icon")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("logo-text")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Предстоящие бронирования"))
		 );

		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("event-types/index"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Выберите тип события")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Пока нет доступных типов событий"))
		 );

		EventTypeDTO type = createType("Запись на звонок", 30);

		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Запись на звонок")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("30 мин")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("/event-types/" + type.getId()))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Выбрать время →")));
	}

	@Test
	void showsCalendarAndAllowsSelectingDateAndSlot() throws Exception {
		EventTypeDTO type = createType("Запись на звонок", 30);

		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}", type.getId()))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("event-types/show"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Запись на звонок")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Информация")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Календарь")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Статус слотов")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Выберите дату в календаре."))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Дата не выбрана")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Время не выбрано")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Нет слотов на этот день")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("декабрь 2026 г.")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("18 св.")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("month=2026-11")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("month=2027-01")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.not(Matchers.containsString("/book?start=")))
		 );

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}", type.getId())
		  .param("month", "2026-12")
		  .param("date", "2026-12-17")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("четверг, 17 декабря")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("09:00 - 09:30")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Свободно")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("30 мин")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.not(Matchers.containsString("/book?start=")))
		 );

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}", type.getId())
		  .param("month", "2026-12")
		  .param("date", "2026-12-17")
		  .param("start", START)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("09:00 - 09:30")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("/event-types/" + type.getId() + "/book?start=" + START_ENCODED))
		 );

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}", type.getId())
		  .param("month", "bad")
		  .param("date", "bad")
		  .param("start", "bad")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Дата не выбрана")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Выберите дату в календаре."))
		 );
	}

	@Test
	void marksOccupiedSlotsAndHandlesUnavailableDates() throws Exception {
		EventTypeDTO type = createType("Запись на звонок", 30);
		bookingService.book(
				type.getId(),
				new BookingCreateDTO(Instant.parse(START), "Пётр", "petr@example.com")
		);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}", type.getId())
		  .param("month", "2026-12")
		  .param("date", "2026-12-17")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Занято")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("17 св.")));
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}", type.getId())
		  .param("month", "2026-12")
		  .param("date", "2026-12-17")
		  .param("start", START)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Время не выбрано")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.not(Matchers.containsString("/book?start=")))
		 );

		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}", type.getId()).param("date", "2026-12-19"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("На эту дату нет слотов.")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Нет слотов на этот день")));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}", type.getId()).param("date", "2026-12-31"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Дата не выбрана")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Выберите дату в календаре."))
		 );
	}

	@Test
	void showsBookingConfirmationAndCreatesBookingSuccessfully() throws Exception {
		EventTypeDTO type = createType("Запись на звонок", 30);

		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}/book", type.getId()).param("start", START))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("bookings/new"))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Подтверждение бронирования"))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Изменить")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("четверг, 17 декабря")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("09:00 - 09:30")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("30 мин")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("placeholder=\"Имя\"")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Подтвердить бронирование"))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("name=\"_csrf\"")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("name=\"start\" value=\"" + START + "\""))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("date=2026-12-17")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Запись на звонок")));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}/book", type.getId())
		  .param("start", "2026-12-17T07:15:00Z")
		 )
		 .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
		 .andExpect(MockMvcResultMatchers.redirectedUrl(
				 "/event-types/" + type.getId() + "?month=2026-12&date=2026-12-17"
		 ));
		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}/book", type.getId()).param("start", "bad"))
		 .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
		 .andExpect(MockMvcResultMatchers.redirectedUrl("/event-types/" + type.getId()));
		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}/book", type.getId()))
		 .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
		 .andExpect(MockMvcResultMatchers.redirectedUrl("/event-types/" + type.getId()));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/event-types/{id}/book", type.getId())
		  .with(SecurityMockMvcRequestPostProcessors.csrf())
		  .param("start", START)
		  .param("guestName", "Анна")
		  .param("guestEmail", "anna@example.com")
		 )
		 .andExpect(MockMvcResultMatchers.status().is3xxRedirection());

		var booking = bookingRepository.findAll().getFirst();
		Assertions.assertThat(booking.getGuestName()).isEqualTo("Анна");

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}/book/success", type.getId())
		  .param("bookingId", booking.getId().toString())
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("bookings/success"))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Бронирование подтверждено. До встречи!"))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Забронировать еще")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("четверг, 17 декабря")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("09:00 - 09:30")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("30 мин")));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/bookings/upcoming"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("bookings/upcoming"))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Предстоящие бронирования"))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Анна")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("anna@example.com")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Слот: 2026-12-17-09:00")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Создано: 16.12.2026, 13:00"))
		 );

		mockMvc
			.perform(MockMvcRequestBuilders.get("/owner"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("owner/index"))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Кабинет владельца календаря"))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Анна")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("anna@example.com")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("17.12.2026, 09:00 - 09:30"))
		 );
	}

	@Test
	void validatesBookingAndReportsConflicts() throws Exception {
		EventTypeDTO type = createType("Запись на звонок", 30);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/event-types/{id}/book", type.getId())
		  .with(SecurityMockMvcRequestPostProcessors.csrf())
		  .param("start", START)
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

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/event-types/{id}/book", type.getId())
		  .with(SecurityMockMvcRequestPostProcessors.csrf())
		  .param("start", "bad")
		  .param("guestName", "Анна")
		  .param("guestEmail", "anna@example.com")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.view().name("error/error"))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Некорректное время бронирования"))
		 );

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/event-types/{id}/book", type.getId())
		  .with(SecurityMockMvcRequestPostProcessors.csrf())
		  .param("start", "2026-12-17T07:15:00Z")
		  .param("guestName", "Анна")
		  .param("guestEmail", "anna@example.com")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.view().name("error/error"))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("вне доступного расписания"))
		 );

		bookingService.book(
				type.getId(),
				new BookingCreateDTO(Instant.parse(START), "Пётр", "petr@example.com")
		);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/event-types/{id}/book", type.getId())
		  .with(SecurityMockMvcRequestPostProcessors.csrf())
		  .param("start", START)
		  .param("guestName", "Анна")
		  .param("guestEmail", "anna@example.com")
		 )
		 .andExpect(MockMvcResultMatchers.status().isConflict())
		 .andExpect(MockMvcResultMatchers.view().name("error/error"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Это время уже занято")));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}/book", type.getId()).param("start", START))
		 .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
		 .andExpect(MockMvcResultMatchers.redirectedUrl(
				 "/event-types/" + type.getId() + "?month=2026-12&date=2026-12-17"
		 ));
	}

	@Test
	void handlesOwnerPageNotFoundAndUpcomingEmpty() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders.get("/owner"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.view().name("owner/index"))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Кабинет владельца календаря"))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("name=\"_csrf\"")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Предстоящие бронирования"))
		 );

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
		  .string(Matchers.containsString("Укажите название типа события"))
		 )
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("value=\"45\"")))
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
			.perform(MockMvcRequestBuilders.get("/bookings/upcoming"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.containsString("Предстоящих бронирований пока нет."))
		 );

		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}", 999))
		 .andExpect(MockMvcResultMatchers.status().isNotFound())
		 .andExpect(MockMvcResultMatchers.view().name("error/error"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Ошибка 404")))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Страница не найдена")))
		 .andExpect(MockMvcResultMatchers
		 	.content()
		  .string(Matchers.not(Matchers.containsString("Exception"))));

		EventTypeDTO typeA = createType("A", 30);
		EventTypeDTO typeB = createType("B", 30);
		bookingService.book(
				typeA.getId(),
				new BookingCreateDTO(Instant.parse(START), "Анна", "anna@example.com")
		);
		var booking = bookingRepository.findAll().getFirst();

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}/book/success", typeB.getId())
		  .param("bookingId", booking.getId().toString())
		 )
		 .andExpect(MockMvcResultMatchers.status().isNotFound())
		 .andExpect(MockMvcResultMatchers.view().name("error/error"))
		 .andExpect(MockMvcResultMatchers.content().string(Matchers.containsString("Страница не найдена")));
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/event-types/{id}/book/success", typeA.getId())
		  .param("bookingId", "999")
		 )
		 .andExpect(MockMvcResultMatchers.status().isNotFound())
		 .andExpect(MockMvcResultMatchers.view().name("error/error"));
		mockMvc
			.perform(MockMvcRequestBuilders.get("/event-types/{id}/book", 999).param("start", START))
		 .andExpect(MockMvcResultMatchers.status().isNotFound());
	}

	private EventTypeDTO createType(String title, int durationMinutes) {
		return eventTypeService.create(new EventTypeCreateDTO(title, "Описание", durationMinutes));
	}
}
