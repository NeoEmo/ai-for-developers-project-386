package hexlet.code.app.service;

import hexlet.code.app.dto.booking.AvailabilityDTO;
import hexlet.code.app.dto.booking.BookingCreateDTO;
import hexlet.code.app.dto.booking.SlotDTO;
import hexlet.code.app.dto.booking.SlotDayDTO;
import hexlet.code.app.dto.booking.SlotStatusDTO;
import hexlet.code.app.dto.eventtype.EventTypeCreateDTO;
import hexlet.code.app.dto.eventtype.EventTypeDTO;
import hexlet.code.app.exception.ResourceNotFoundException;
import hexlet.code.app.repository.BookingRepository;
import hexlet.code.app.repository.EventTypeRepository;
import hexlet.code.app.support.MutableClock;
import hexlet.code.app.support.TestClockConfig;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.assertj.core.api.Assertions;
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
		EventTypeDTO type = eventTypeService.create(new EventTypeCreateDTO("Консультация", "Описание", 60));

		AvailabilityDTO availability = availabilityService.getAvailability(type.getId());

		Assertions.assertThat(availability.getEventTypeId()).isEqualTo(type.getId());
		Assertions.assertThat(availability.getTimezone()).isEqualTo("Europe/Moscow");
		Assertions.assertThat(availability.getWindowStart()).isEqualTo(LocalDate.of(2026, 12, 17));
		Assertions.assertThat(availability.getWindowEnd()).isEqualTo(LocalDate.of(2026, 12, 31));
		Assertions.assertThat(availability.getStepMinutes()).isEqualTo(30);
		Assertions.assertThat(availability.getDays()).hasSize(14);

		SlotDayDTO thursday = availability.getDays().getFirst();
		Assertions.assertThat(thursday.getDate()).isEqualTo(LocalDate.of(2026, 12, 17));
		Assertions.assertThat(thursday.getSlots()).hasSize(17);
		SlotDTO firstSlot = thursday.getSlots().getFirst();
		Assertions.assertThat(firstSlot.getStart()).isEqualTo(Instant.parse("2026-12-17T06:00:00Z"));
		Assertions.assertThat(firstSlot.getEnd()).isEqualTo(Instant.parse("2026-12-17T07:00:00Z"));

		SlotDayDTO saturday = availability.getDays().get(2);
		Assertions.assertThat(saturday.getDate()).isEqualTo(LocalDate.of(2026, 12, 19));
		Assertions.assertThat(saturday.getSlots()).isEmpty();

		SlotDayDTO sunday = availability.getDays().get(3);
		Assertions.assertThat(sunday.getDate()).isEqualTo(LocalDate.of(2026, 12, 20));
		Assertions.assertThat(sunday.getSlots()).isEmpty();
	}

	@Test
	void removesOccupiedAndOverlappingSlotsAcrossEventTypes() {
		EventTypeDTO typeA = eventTypeService.create(new EventTypeCreateDTO("A", "", 60));
		EventTypeDTO typeB = eventTypeService.create(new EventTypeCreateDTO("B", "", 60));
		Instant bookingStart = Instant.parse("2026-12-17T06:00:00Z");

		bookingService.book(typeA.getId(), new BookingCreateDTO(bookingStart, "Иван", "ivan@example.com"));

		AvailabilityDTO availabilityA = availabilityService.getAvailability(typeA.getId());
		List<SlotDTO> slotsA = availabilityA.getDays().getFirst().getSlots();
		Assertions.assertThat(slotsA).hasSize(15);
		Assertions
			.assertThat(slotsA)
		 .extracting(SlotDTO::getStart)
		 .doesNotContain(Instant.parse("2026-12-17T06:00:00Z"), Instant.parse("2026-12-17T06:30:00Z"))
		 .contains(Instant.parse("2026-12-17T07:00:00Z"));

		AvailabilityDTO availabilityB = availabilityService.getAvailability(typeB.getId());
		List<SlotDTO> slotsB = availabilityB.getDays().getFirst().getSlots();
		Assertions
			.assertThat(slotsB)
		 .extracting(SlotDTO::getStart)
		 .doesNotContain(Instant.parse("2026-12-17T06:00:00Z"), Instant.parse("2026-12-17T06:30:00Z"))
		 .contains(Instant.parse("2026-12-17T07:00:00Z"));
	}

	@Test
	void throwsNotFoundForUnknownEventType() {
		Assertions
			.assertThatThrownBy(() -> availabilityService.getAvailability(999L))
		 .isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void returnsDaySlotsWithOccupiedStatuses() {
		EventTypeDTO type = eventTypeService.create(new EventTypeCreateDTO("Консультация", "", 60));
		LocalDate date = LocalDate.of(2026, 12, 17);

		List<SlotStatusDTO> initial = availabilityService.getDaySlots(type.getId(), date);
		Assertions.assertThat(initial).hasSize(17);
		Assertions.assertThat(initial).allMatch(SlotStatusDTO::isAvailable);
		Assertions.assertThat(initial.getFirst().getStart()).isEqualTo(Instant.parse("2026-12-17T06:00:00Z"));

		bookingService.book(
				type.getId(),
				new BookingCreateDTO(Instant.parse("2026-12-17T06:00:00Z"), "Иван", "ivan@example.com")
		);

		List<SlotStatusDTO> afterBooking = availabilityService.getDaySlots(type.getId(), date);
		Assertions
			.assertThat(afterBooking)
		 .filteredOn(slot -> slot.getStart().equals(Instant.parse("2026-12-17T06:00:00Z")))
		 .singleElement()
		 .extracting(SlotStatusDTO::isAvailable)
		 .isEqualTo(false);
		Assertions
			.assertThat(afterBooking)
		 .filteredOn(slot -> slot.getStart().equals(Instant.parse("2026-12-17T06:30:00Z")))
		 .singleElement()
		 .extracting(SlotStatusDTO::isAvailable)
		 .isEqualTo(false);
		Assertions
			.assertThat(afterBooking)
		 .filteredOn(slot -> slot.getStart().equals(Instant.parse("2026-12-17T07:00:00Z")))
		 .singleElement()
		 .extracting(SlotStatusDTO::isAvailable)
		 .isEqualTo(true);
	}

	@Test
	void returnsEmptyDaySlotsForWeekendAndOutsideWindow() {
		EventTypeDTO type = eventTypeService.create(new EventTypeCreateDTO("Консультация", "", 60));

		Assertions
			.assertThat(availabilityService.getDaySlots(type.getId(), LocalDate.of(2026, 12, 19)))
		 .isEmpty();
		Assertions
			.assertThat(availabilityService.getDaySlots(type.getId(), LocalDate.of(2026, 12, 16)))
		 .isEmpty();
		Assertions
			.assertThatThrownBy(() -> availabilityService.getDaySlots(999L, LocalDate.of(2026, 12, 17)))
		 .isInstanceOf(ResourceNotFoundException.class);
	}
}
