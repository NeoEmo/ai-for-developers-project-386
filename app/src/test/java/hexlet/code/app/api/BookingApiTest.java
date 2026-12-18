package hexlet.code.app.api;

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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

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
	void rejectsOverlappingBookingsWithBusyTimeMessage() throws Exception {
		Long typeA = createType("Консультация", 60);
		Long typeB = createType("Другая встреча", 60);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeA)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-17T06:00:00Z", "Иван", "ivan@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.id").isNumber())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.eventTypeId").value(typeA))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.eventTypeTitle").value("Консультация"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.start").value("2026-12-17T06:00:00Z"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.end").value("2026-12-17T07:00:00Z"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.guestName").value("Иван"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.guestEmail").value("ivan@example.com"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.createdAt").value("2026-12-16T10:00:00Z"));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeA)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-17T06:00:00Z", "Пётр", "petr@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isConflict())
		 .andExpect(MockMvcResultMatchers
		 	.jsonPath("$.message")
		  .value("Это время уже занято. Выберите другое время.")
		 );

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeB)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-17T06:30:00Z", "Пётр", "petr@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isConflict())
		 .andExpect(MockMvcResultMatchers
		 	.jsonPath("$.message")
		  .value("Это время уже занято. Выберите другое время.")
		 );
	}

	@Test
	void allowsBackToBackBookingStartingAtPreviousEnd() throws Exception {
		Long typeA = createType("Консультация", 60);
		Long typeB = createType("Другая встреча", 60);

		createBooking(typeA, "2026-12-17T06:00:00Z", "Иван", "ivan@example.com");

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeB)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-17T07:00:00Z", "Пётр", "petr@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.eventTypeId").value(typeB))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.start").value("2026-12-17T07:00:00Z"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.end").value("2026-12-17T08:00:00Z"));
	}

	@Test
	void validatesBookingRequests() throws Exception {
		Long typeId = createType("Консультация", 60);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeId)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-17T06:15:00Z", "Иван", "ivan@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.message").exists());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeId)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-17T14:30:00Z", "Иван", "ivan@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeId)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-19T06:00:00Z", "Иван", "ivan@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeId)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-16T06:00:00Z", "Иван", "ivan@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeId)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-31T06:00:00Z", "Иван", "ivan@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeId)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-17T06:00:00Z", " ", "ivan@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.details").isArray());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", typeId)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-17T06:00:00Z", "Иван", "not-an-email"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", 999)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody("2026-12-17T06:00:00Z", "Иван", "ivan@example.com"))
		 )
		 .andExpect(MockMvcResultMatchers.status().isNotFound());
	}

	@Test
	void listsUpcomingBookingsAcrossEventTypesOrderedByStartAndExcludesStarted() throws Exception {
		Long typeA = createType("Консультация", 60);
		Long typeB = createType("Другая встреча", 30);

		createBooking(typeA, "2026-12-17T08:00:00Z", "Иван", "ivan@example.com");
		createBooking(typeB, "2026-12-17T06:00:00Z", "Пётр", "petr@example.com");
		createBooking(typeB, "2026-12-17T07:00:00Z", "Анна", "anna@example.com");

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/bookings/upcoming"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(3))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].eventTypeId").value(typeB))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].eventTypeTitle").value("Другая встреча"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].start").value("2026-12-17T06:00:00Z"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].guestName").value("Пётр"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[1].eventTypeId").value(typeB))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[1].start").value("2026-12-17T07:00:00Z"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[1].guestName").value("Анна"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[2].eventTypeId").value(typeA))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[2].eventTypeTitle").value("Консультация"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[2].start").value("2026-12-17T08:00:00Z"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[2].guestName").value("Иван"));

		clock.setInstant(Instant.parse("2026-12-17T07:00:00Z"));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/bookings/upcoming"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(2))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].eventTypeId").value(typeB))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].start").value("2026-12-17T07:00:00Z"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[1].eventTypeId").value(typeA))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[1].start").value("2026-12-17T08:00:00Z"));

		clock.setInstant(Instant.parse("2026-12-17T07:00:01Z"));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/bookings/upcoming"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].eventTypeId").value(typeA))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].start").value("2026-12-17T08:00:00Z"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].guestName").value("Иван"));
	}

	private Long createType(String title, int durationMinutes) throws Exception {
		String response = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
								{"title":"%s","description":"Описание","durationMinutes":%d}
								"""
		  	.formatted(title, durationMinutes)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andReturn()
		 .getResponse()
		 .getContentAsString();
		return ((Number) JsonPath.read(response, "$.id")).longValue();
	}

	private Long createBooking(Long eventTypeId, String start, String guestName, String guestEmail)
			throws Exception {
		String response = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types/{id}/bookings", eventTypeId)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(bookingBody(start, guestName, guestEmail))
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.eventTypeId").value(eventTypeId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.start").value(start))
		 .andReturn()
		 .getResponse()
		 .getContentAsString();
		return ((Number) JsonPath.read(response, "$.id")).longValue();
	}

	private String bookingBody(String start, String guestName, String guestEmail) {
		return """
				{"start":"%s","guestName":"%s","guestEmail":"%s"}
				"""
			.formatted(start, guestName, guestEmail);
	}
}
