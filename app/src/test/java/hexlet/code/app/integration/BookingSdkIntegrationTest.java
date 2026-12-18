package hexlet.code.app.integration;

import hexlet.code.app.repository.BookingRepository;
import hexlet.code.app.repository.EventTypeRepository;
import hexlet.code.app.sdk.api.BookingsApi;
import hexlet.code.app.sdk.api.EventTypesApi;
import hexlet.code.app.sdk.invoker.ApiClient;
import hexlet.code.app.sdk.invoker.ApiException;
import hexlet.code.app.sdk.model.Availability;
import hexlet.code.app.sdk.model.Booking;
import hexlet.code.app.sdk.model.BookingCreate;
import hexlet.code.app.sdk.model.EventType;
import hexlet.code.app.sdk.model.EventTypeCreate;
import hexlet.code.app.sdk.model.Slot;
import hexlet.code.app.sdk.model.SlotDay;
import hexlet.code.app.support.MutableClock;
import hexlet.code.app.support.TestClockConfig;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestClockConfig.class)
class BookingSdkIntegrationTest {
	@LocalServerPort
	private int port;
	@Autowired
	private BookingRepository bookingRepository;
	@Autowired
	private EventTypeRepository eventTypeRepository;
	@Autowired
	private MutableClock clock;
	private EventTypesApi eventTypesApi;
	private BookingsApi bookingsApi;

	@BeforeEach
	void setUp() {
		bookingRepository.deleteAll();
		eventTypeRepository.deleteAll();
		clock.reset();

		ApiClient apiClient = new ApiClient();
		apiClient.setBasePath("http://localhost:" + port);
		eventTypesApi = new EventTypesApi(apiClient);
		bookingsApi = new BookingsApi(apiClient);
	}

	@Test
	void fullBookingFlowWorksThroughGeneratedSdk() throws Exception {
		EventType created = eventTypesApi.createEventType(new EventTypeCreate()
			.title("SDK встреча")
		 .description("Проверка контракта")
		 .durationMinutes(60)
		);

		Assertions.assertThat(created.getId()).isNotNull();
		Assertions.assertThat(created.getTitle()).isEqualTo("SDK встреча");
		Assertions.assertThat(created.getDurationMinutes()).isEqualTo(60);

		List<EventType> eventTypes = eventTypesApi.listEventTypes();
		Assertions.assertThat(eventTypes).extracting(EventType::getId).contains(created.getId());
		Assertions.assertThat(eventTypesApi.getEventType(created.getId()).getTitle()).isEqualTo("SDK встреча");

		Availability availability = eventTypesApi.getEventTypeSlots(created.getId());
		Assertions.assertThat(availability.getEventTypeId()).isEqualTo(created.getId());
		Assertions.assertThat(availability.getTimezone()).isEqualTo("Europe/Moscow");
		Assertions.assertThat(availability.getDays()).hasSize(14);

		SlotDay firstWorkDay =
				availability
			.getDays()
		 .stream()
		 .filter(day -> !day.getSlots().isEmpty())
		 .findFirst()
		 .orElseThrow();
		Slot firstSlot = firstWorkDay.getSlots().getFirst();

		Booking booking = eventTypesApi.createBooking(
				created.getId(),
				new BookingCreate().start(firstSlot.getStart()).guestName("SDK Гость").guestEmail("sdk@example.com")
		);

		Assertions.assertThat(booking.getId()).isNotNull();
		Assertions.assertThat(booking.getEventTypeId()).isEqualTo(created.getId());
		Assertions.assertThat(booking.getStart().toInstant()).isEqualTo(firstSlot.getStart().toInstant());
		Assertions
			.assertThat(booking.getEnd().toInstant())
		 .isEqualTo(firstSlot.getStart().toInstant().plusSeconds(60 * 60));

		Assertions
			.assertThatThrownBy(() -> eventTypesApi.createBooking(
				 created.getId(),
				 new BookingCreate()
				 	.start(firstSlot.getStart())
				  .guestName("Другой гость")
				  .guestEmail("other@example.com")
		 ))
		 .isInstanceOf(ApiException.class)
		 .satisfies(ex -> {
			 ApiException apiException = (ApiException) ex;
			 Assertions.assertThat(apiException.getCode()).isEqualTo(409);
			 Assertions
			 	.assertThat(apiException.getResponseBody())
			  .contains("Это время уже занято. Выберите другое время.");
		 });

		EventType secondType = eventTypesApi.createEventType(new EventTypeCreate()
			.title("SDK встреча 2")
		 .description("Второй тип события")
		 .durationMinutes(30)
		);

		Assertions
			.assertThatThrownBy(() -> eventTypesApi.createBooking(
				 secondType.getId(),
				 new BookingCreate()
				 	.start(firstSlot.getStart().plusSeconds(30 * 60))
				  .guestName("Третий гость")
				  .guestEmail("third@example.com")
		 ))
		 .isInstanceOf(ApiException.class)
		 .satisfies(ex -> {
			 ApiException apiException = (ApiException) ex;
			 Assertions.assertThat(apiException.getCode()).isEqualTo(409);
			 Assertions
			 	.assertThat(apiException.getResponseBody())
			  .contains("Это время уже занято. Выберите другое время.");
		 });

		Booking secondBooking = eventTypesApi.createBooking(
				secondType.getId(),
				new BookingCreate()
					.start(firstSlot.getStart().plusSeconds(60 * 60))
				 .guestName("Третий гость")
				 .guestEmail("third@example.com")
		);

		Assertions.assertThat(secondBooking.getEventTypeId()).isEqualTo(secondType.getId());
		Assertions
			.assertThat(secondBooking.getStart().toInstant())
		 .isEqualTo(firstSlot.getStart().toInstant().plusSeconds(60 * 60));
		Assertions
			.assertThat(secondBooking.getEnd().toInstant())
		 .isEqualTo(firstSlot.getStart().toInstant().plusSeconds(90 * 60));

		List<Booking> upcoming = bookingsApi.listUpcomingBookings();
		Assertions
			.assertThat(upcoming)
		 .extracting(Booking::getEventTypeTitle)
		 .containsExactly("SDK встреча", "SDK встреча 2");
		Assertions
			.assertThat(upcoming)
		 .extracting(item -> item.getStart().toInstant())
		 .containsExactly(booking.getStart().toInstant(), secondBooking.getStart().toInstant());
	}
}
