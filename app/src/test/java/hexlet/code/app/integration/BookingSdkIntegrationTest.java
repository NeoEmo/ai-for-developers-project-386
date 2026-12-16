package hexlet.code.app.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
                .durationMinutes(60));

        assertThat(created.getId()).isNotNull();
        assertThat(created.getTitle()).isEqualTo("SDK встреча");
        assertThat(created.getDurationMinutes()).isEqualTo(60);

        List<EventType> eventTypes = eventTypesApi.listEventTypes();
        assertThat(eventTypes).extracting(EventType::getId).contains(created.getId());
        assertThat(eventTypesApi.getEventType(created.getId()).getTitle()).isEqualTo("SDK встреча");

        Availability availability = eventTypesApi.getEventTypeSlots(created.getId());
        assertThat(availability.getEventTypeId()).isEqualTo(created.getId());
        assertThat(availability.getTimezone()).isEqualTo("Europe/Moscow");
        assertThat(availability.getDays()).hasSize(14);

        SlotDay firstWorkDay = availability.getDays().stream()
                .filter(day -> !day.getSlots().isEmpty())
                .findFirst()
                .orElseThrow();
        Slot firstSlot = firstWorkDay.getSlots().getFirst();

        Booking booking = eventTypesApi.createBooking(created.getId(), new BookingCreate()
                .start(firstSlot.getStart())
                .guestName("SDK Гость")
                .guestEmail("sdk@example.com"));

        assertThat(booking.getId()).isNotNull();
        assertThat(booking.getEventTypeId()).isEqualTo(created.getId());
        assertThat(booking.getStart().toInstant()).isEqualTo(firstSlot.getStart().toInstant());
        assertThat(booking.getEnd().toInstant())
                .isEqualTo(firstSlot.getStart().toInstant().plusSeconds(60 * 60));

        assertThatThrownBy(() -> eventTypesApi.createBooking(created.getId(), new BookingCreate()
                .start(firstSlot.getStart())
                .guestName("Другой гость")
                .guestEmail("other@example.com")))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getCode()).isEqualTo(409));

        List<Booking> upcoming = bookingsApi.listUpcomingBookings();
        assertThat(upcoming).extracting(Booking::getId).contains(booking.getId());
        assertThat(bookingsApi.listUpcomingBookings())
                .allSatisfy(item -> assertThat(item.getEventTypeTitle()).isEqualTo("SDK встреча"));
    }
}
