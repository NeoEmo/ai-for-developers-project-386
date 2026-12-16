package hexlet.code.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import hexlet.code.app.dto.booking.BookingCreateDTO;
import hexlet.code.app.dto.booking.BookingDTO;
import hexlet.code.app.dto.eventtype.EventTypeCreateDTO;
import hexlet.code.app.dto.eventtype.EventTypeDTO;
import hexlet.code.app.exception.InvalidBookingTimeException;
import hexlet.code.app.exception.InvalidRequestException;
import hexlet.code.app.exception.ResourceNotFoundException;
import hexlet.code.app.exception.SlotUnavailableException;
import hexlet.code.app.repository.BookingRepository;
import hexlet.code.app.repository.EventTypeRepository;
import hexlet.code.app.support.MutableClock;
import hexlet.code.app.support.TestClockConfig;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestClockConfig.class)
class BookingServiceTest {

    private static final Instant START = Instant.parse("2026-12-17T06:00:00Z");

    @Autowired
    private EventTypeService eventTypeService;
    @Autowired
    private BookingService bookingService;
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
    void booksAvailableSlot() {
        EventTypeDTO type = createType("Консультация", 60);

        BookingDTO booking = bookingService.book(type.getId(),
                new BookingCreateDTO(START, "Иван", "ivan@example.com"));

        assertThat(booking.getId()).isNotNull();
        assertThat(booking.getEventTypeId()).isEqualTo(type.getId());
        assertThat(booking.getEventTypeTitle()).isEqualTo("Консультация");
        assertThat(booking.getStart()).isEqualTo(START);
        assertThat(booking.getEnd()).isEqualTo(Instant.parse("2026-12-17T07:00:00Z"));
        assertThat(booking.getGuestName()).isEqualTo("Иван");
        assertThat(booking.getGuestEmail()).isEqualTo("ivan@example.com");
        assertThat(booking.getCreatedAt()).isEqualTo(clock.instant());
        assertThat(bookingRepository.count()).isEqualTo(1);
    }

    @Test
    void rejectsOverlappingSlotsOfDifferentEventTypes() {
        EventTypeDTO typeA = createType("A", 60);
        EventTypeDTO typeB = createType("B", 60);
        bookingService.book(typeA.getId(), new BookingCreateDTO(START, "Иван", "ivan@example.com"));

        assertThatThrownBy(() -> bookingService.book(typeB.getId(),
                new BookingCreateDTO(Instant.parse("2026-12-17T06:30:00Z"), "Пётр", "petr@example.com")))
                .isInstanceOf(SlotUnavailableException.class);

        assertThatThrownBy(() -> bookingService.book(typeA.getId(),
                new BookingCreateDTO(START, "Пётр", "petr@example.com")))
                .isInstanceOf(SlotUnavailableException.class);

        assertThat(bookingRepository.count()).isEqualTo(1);
    }

    @Test
    void allowsBackToBackBookings() {
        EventTypeDTO typeA = createType("A", 60);
        EventTypeDTO typeB = createType("B", 60);
        bookingService.book(typeA.getId(), new BookingCreateDTO(START, "Иван", "ivan@example.com"));

        BookingDTO second = bookingService.book(typeB.getId(),
                new BookingCreateDTO(Instant.parse("2026-12-17T07:00:00Z"), "Пётр", "petr@example.com"));

        assertThat(second.getEnd()).isEqualTo(Instant.parse("2026-12-17T08:00:00Z"));
        assertThat(bookingRepository.count()).isEqualTo(2);
    }

    @Test
    void rejectsTimesOutsideScheduleRules() {
        EventTypeDTO type = createType("Консультация", 60);

        assertThatThrownBy(() -> bookingService.book(type.getId(),
                new BookingCreateDTO(Instant.parse("2026-12-17T06:15:00Z"), "Иван", "ivan@example.com")))
                .isInstanceOf(InvalidBookingTimeException.class);
        assertThatThrownBy(() -> bookingService.book(type.getId(),
                new BookingCreateDTO(Instant.parse("2026-12-17T14:30:00Z"), "Иван", "ivan@example.com")))
                .isInstanceOf(InvalidBookingTimeException.class);
        assertThatThrownBy(() -> bookingService.book(type.getId(),
                new BookingCreateDTO(Instant.parse("2026-12-19T06:00:00Z"), "Иван", "ivan@example.com")))
                .isInstanceOf(InvalidBookingTimeException.class);
        assertThatThrownBy(() -> bookingService.book(type.getId(),
                new BookingCreateDTO(Instant.parse("2026-12-16T06:00:00Z"), "Иван", "ivan@example.com")))
                .isInstanceOf(InvalidBookingTimeException.class);
        assertThatThrownBy(() -> bookingService.book(type.getId(),
                new BookingCreateDTO(Instant.parse("2026-12-31T06:00:00Z"), "Иван", "ivan@example.com")))
                .isInstanceOf(InvalidBookingTimeException.class);
    }

    @Test
    void validatesRequestFieldsAndUnknownEventType() {
        EventTypeDTO type = createType("Консультация", 60);

        assertThatThrownBy(() -> bookingService.book(type.getId(),
                new BookingCreateDTO(START, " ", "ivan@example.com")))
                .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> bookingService.book(type.getId(),
                new BookingCreateDTO(START, "Иван", "not-an-email")))
                .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> bookingService.book(999L,
                new BookingCreateDTO(START, "Иван", "ivan@example.com")))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> eventTypeService.create(new EventTypeCreateDTO("Плохая", "", 45)))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void concurrentBookingsCreateExactlyOneBooking() throws Exception {
        EventTypeDTO type = createType("Конкурентная", 60);
        int threads = 8;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < threads; i++) {
                int index = i;
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    try {
                        bookingService.book(type.getId(), new BookingCreateDTO(
                                START,
                                "Гость " + index,
                                "guest" + index + "@example.com"
                        ));
                        return "ok";
                    } catch (SlotUnavailableException ex) {
                        return "conflict";
                    }
                }));
            }

            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            List<String> results = new ArrayList<>();
            for (Future<String> future : futures) {
                results.add(future.get(15, TimeUnit.SECONDS));
            }

            assertThat(results).containsOnlyOnce("ok");
            assertThat(results.stream().filter("ok"::equals).count()).isEqualTo(1);
            assertThat(results.stream().filter("conflict"::equals).count()).isEqualTo(threads - 1);
        } finally {
            executor.shutdownNow();
        }

        assertThat(bookingRepository.count()).isEqualTo(1);
    }

    @Test
    void upcomingBookingsAreOrderedAndExcludeStarted() {
        EventTypeDTO type = createType("Консультация", 60);
        bookingService.book(type.getId(), new BookingCreateDTO(START, "Иван", "ivan@example.com"));
        bookingService.book(type.getId(), new BookingCreateDTO(
                Instant.parse("2026-12-17T07:00:00Z"), "Пётр", "petr@example.com"));

        List<BookingDTO> upcoming = bookingService.upcoming();
        assertThat(upcoming).extracting(BookingDTO::getStart)
                .containsExactly(Instant.parse("2026-12-17T06:00:00Z"),
                        Instant.parse("2026-12-17T07:00:00Z"));

        clock.setInstant(Instant.parse("2026-12-17T06:30:00Z"));
        List<BookingDTO> later = bookingService.upcoming();
        assertThat(later).hasSize(1);
        assertThat(later.getFirst().getGuestName()).isEqualTo("Пётр");
    }

    private EventTypeDTO createType(String title, int durationMinutes) {
        return eventTypeService.create(new EventTypeCreateDTO(title, "Описание", durationMinutes));
    }
}
