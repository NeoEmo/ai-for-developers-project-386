package hexlet.code.app.api;

import com.jayway.jsonpath.JsonPath;
import hexlet.code.app.repository.BookingRepository;
import hexlet.code.app.repository.EventTypeRepository;
import hexlet.code.app.support.MutableClock;
import hexlet.code.app.support.TestClockConfig;
import org.assertj.core.api.Assertions;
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
		String response = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
								{"title":"Консультация","description":"Описание","durationMinutes":60}
								""")
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.id").isNumber())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Консультация"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.description").value("Описание"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.durationMinutes").value(60))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.createdAt").value("2026-12-16T10:00:00Z"))
		 .andReturn()
		 .getResponse()
		 .getContentAsString();

		Long id = ((Number) JsonPath.read(response, "$.id")).longValue();

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/event-types"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(id))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].title").value("Консультация"));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/event-types/{id}", id))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(id))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.durationMinutes").value(60));
	}

	@Test
	void validatesCreateRequest() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
								{"title":"Встреча","durationMinutes":45}
								""")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.message").exists());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
								{"title":"","durationMinutes":15}
								""")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Некорректные данные запроса"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.details").isArray());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{not-json")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Некорректный запрос"));
	}

	@Test
	void returnsNotFoundForUnknownEventType() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/event-types/{id}", 999))
		 .andExpect(MockMvcResultMatchers.status().isNotFound())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.message").exists());

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/event-types/{id}/slots", 999))
		 .andExpect(MockMvcResultMatchers.status().isNotFound())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.message").exists());
	}

	@Test
	void returnsSlotsForBookingWindow() throws Exception {
		String response = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/event-types")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
								{"title":"Часовая встреча","description":"","durationMinutes":60}
								""")
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andReturn()
		 .getResponse()
		 .getContentAsString();
		Long id = ((Number) JsonPath.read(response, "$.id")).longValue();

		String slotsResponse = mockMvc
			.perform(MockMvcRequestBuilders.get("/api/event-types/{id}/slots", id))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.eventTypeId").value(id))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.timezone").value("Europe/Moscow"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.windowStart").value("2026-12-17"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.windowEnd").value("2026-12-31"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.stepMinutes").value(30))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.days.length()").value(14))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.days[0].date").value("2026-12-17"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.days[0].slots.length()").value(17))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.days[0].slots[0].start").value("2026-12-17T06:00:00Z"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.days[0].slots[0].end").value("2026-12-17T07:00:00Z"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.days[2].date").value("2026-12-19"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.days[2].slots").isEmpty())
		 .andReturn()
		 .getResponse()
		 .getContentAsString();

		Assertions.assertThat(slotsResponse).contains("\"days\"");
	}
}
