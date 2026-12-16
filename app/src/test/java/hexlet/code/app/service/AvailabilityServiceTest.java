package hexlet.code.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import hexlet.code.app.dto.booking.AvailabilityDTO;
import hexlet.code.app.dto.booking.BookingCreateDTO;
import hexlet.code.app.dto.booking.SlotDTO;
import hexlet.code.app.dto.booking.SlotDayDTO;
import hexlet.code.app.dto.eventtype.EventTypeCreateDTO;
import hexlet.code.app.dto.eventtype.EventTypeDTO;
import hexlet.code.app.exception.ResourceNotFoundException;
import hexlet.code.app.exception.SlotUnavailableException;
import hexlet.code.app.repository.BookingRepository;
import hexlet.code.app.repository.EventTypeRepository;
import hexlet.code.app.support.MutableClock;
import hexlet.code.app.support.TestClockConfig;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestClockConfig.class)
class AvailabilityServiceTest {

    @Autowired
    private EventTypeService eventTypeService;
    @Autowired
    private AvailabilityService availabilityService;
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
    void returnsFourteenDaysInOwnerTimezoneWithFreeSlots() {
        EventTypeDTO type = eventTypeService.create(
                new EventTypeCreateDTO("Консультация", "Описание", 60));

        AvailabilityDTO availability = availabilityService.getAvailability(type.getId());

        assertThat(availability.getEventTypeId()).isEqualTo(type.getId());
        assertThat(availability.getTimezone()).isEqualTo("Europe/Moscow");
        assertThat(availability.getWindowStart()).isEqualTo(LocalDate.of(2026, 12, 17));
        assertThat(availability.getWindowEnd()).isEqualTo(LocalDate.of(2026, 12, 31));
        assertThat(availability.getStepMinutes()).isEqualTo(30);
        assertThat(availability.getDays()).hasSize(14);

        SlotDayDTO thursday = availability.getDays().getFirst();
        assertThat(thursday.getDate()).isEqualTo(LocalDate.of(2026, 12, 17));
        assertThat(thursday.getSlots()).hasSize(17);
        SlotDTO firstSlot = thursday.getSlots().getFirst();
        assertThat(firstSlot.getStart()).isEqualTo(Instant.parse("2026-12-17T06:00:00Z"));
        assertThat(firstSlot.getEnd()).isEqualTo(Instant.parse("2026-12-17T07:00:00Z"));

        SlotDayDTO saturday = availability.getDays().get(2);
        assertThat(saturday.getDate()).isEqualTo(LocalDate.of(2026, 12, 19));
        assertThat(saturday.getSlots()).isEmpty();

        SlotDayDTO sunday = availability.getDays().get(3);
        assertThat(sunday.getDate()).isEqualTo(LocalDate.of(2026, 12, 20));
        assertThat(sunday.getSlots()).isEmpty();
    }

    @Test
    void removesOccupiedAndOverlappingSlotsAcrossEventTypes() {
        EventTypeDTO typeA = eventTypeService.create(new EventTypeCreateDTO("A", "", 60));
        EventTypeDTO typeB = eventTypeService.create(new EventTypeCreateDTO("B", "", 60));
        Instant bookingStart = Instant.parse("2026-12-17T06:00:00Z");

        bookingService.book(typeA.getId(), new BookingCreateDTO(bookingStart, "Иван", "ivan@example.com"));

        AvailabilityDTO availabilityA = availabilityService.getAvailability(typeA.getId());
        List<SlotDTO> slotsA = availabilityA.getDays().getFirst().getSlots();
        assertThat(slotsA).hasSize(15);
        assertThat(slotsA).extracting(SlotDTO::getStart)
                .doesNotContain(Instant.parse("2026-12-17T06:00:00Z"),
                        Instant.parse("2026-12-17T06:30:00Z"))
                .contains(Instant.parse("2026-12-17T07:00:00Z"));

        AvailabilityDTO availabilityB = availabilityService.getAvailability(typeB.getId());
        List<SlotDTO> slotsB = availabilityB.getDays().getFirst().getSlots();
        assertThat(slotsB).extracting(SlotDTO::getStart)
                .doesNotContain(Instant.parse("2026-12-17T06:00:00Z"),
                        Instant.parse("2026-12-17T06:30:00Z"))
                .contains(Instant.parse("2026-12-17T07:00:00Z"));
    }

    @Test
    void throwsNotFoundForUnknownEventType() {
        assertThatThrownBy(() -> availabilityService.getAvailability(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
