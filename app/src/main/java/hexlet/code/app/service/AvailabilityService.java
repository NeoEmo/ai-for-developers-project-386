package hexlet.code.app.service;

import hexlet.code.app.config.ScheduleProperties;
import hexlet.code.app.dto.booking.AvailabilityDTO;
import hexlet.code.app.dto.booking.SlotDTO;
import hexlet.code.app.dto.booking.SlotDayDTO;
import hexlet.code.app.dto.booking.SlotStatusDTO;
import hexlet.code.app.exception.ResourceNotFoundException;
import hexlet.code.app.model.Booking;
import hexlet.code.app.model.EventType;
import hexlet.code.app.repository.BookingRepository;
import hexlet.code.app.repository.EventTypeRepository;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AvailabilityService {
	private final EventTypeRepository eventTypeRepository;
	private final BookingRepository bookingRepository;
	private final ScheduleService scheduleService;
	private final ScheduleProperties properties;

	@Transactional(readOnly = true)
	public AvailabilityDTO getAvailability(Long eventTypeId) {
		EventType eventType = findEventType(eventTypeId);

		LocalDate windowStart = scheduleService.windowStart();
		LocalDate windowEnd = scheduleService.windowEnd();
		Instant windowStartInstant = scheduleService.startOfDay(windowStart);
		Instant windowEndInstant = scheduleService.startOfDay(windowEnd);
		List<Booking> bookings = bookingRepository.findByEndAtGreaterThanAndStartAtLessThanOrderByStartAtAsc(
				windowStartInstant,
				windowEndInstant
		);

		Instant now = scheduleService.now();
		int duration = eventType.getDurationMinutes();
		List<SlotDayDTO> days = new ArrayList<>();
		for (LocalDate date : scheduleService.windowDates()) {
			List<SlotDTO> slots = new ArrayList<>();
			if (scheduleService.isWorkDay(date)) {
				for (Instant start : scheduleService.candidateStarts(date, duration)) {
					Instant end = start.plus(Duration.ofMinutes(duration));
					if (start.isBefore(now)) {
						continue;
					}
					if (!overlapsAny(bookings, start, end)) {
						slots.add(new SlotDTO(start, end));
					}
				}
			}
			days.add(new SlotDayDTO(date, slots));
		}

		return new AvailabilityDTO(
				eventType.getId(),
				properties.getTimezone(),
				windowStart,
				windowEnd,
				properties.getStepMinutes(),
				days
		);
	}

	@Transactional(readOnly = true)
	public List<SlotStatusDTO> getDaySlots(Long eventTypeId, LocalDate date) {
		EventType eventType = findEventType(eventTypeId);
		int duration = eventType.getDurationMinutes();
		if (!scheduleService.isWithinWindow(date) || !scheduleService.isWorkDay(date)) {
			return List.of();
		}
		Instant dayStart = scheduleService.startOfDay(date);
		Instant dayEnd = scheduleService.startOfDay(date.plusDays(1));
		List<Booking> bookings =
				bookingRepository.findByEndAtGreaterThanAndStartAtLessThanOrderByStartAtAsc(dayStart, dayEnd);
		Instant now = scheduleService.now();
		List<SlotStatusDTO> result = new ArrayList<>();
		for (Instant start : scheduleService.candidateStarts(date, duration)) {
			Instant end = start.plus(Duration.ofMinutes(duration));
			boolean available = !start.isBefore(now) && !overlapsAny(bookings, start, end);
			result.add(new SlotStatusDTO(start, end, available));
		}
		return result;
	}

	@Transactional(readOnly = true)
	public boolean isSlotOccupied(Instant start, Instant end) {
		return bookingRepository.existsByStartAtLessThanAndEndAtGreaterThan(end, start);
	}

	private EventType findEventType(Long eventTypeId) {
		return eventTypeRepository
			.findById(eventTypeId)
		 .orElseThrow(() -> new ResourceNotFoundException("Тип встречи не найден: " + eventTypeId));
	}

	private boolean overlapsAny(List<Booking> bookings, Instant start, Instant end) {
		for (Booking booking : bookings) {
			if (booking.getStartAt().isBefore(end) && booking.getEndAt().isAfter(start)) {
				return true;
			}
		}
		return false;
	}
}
