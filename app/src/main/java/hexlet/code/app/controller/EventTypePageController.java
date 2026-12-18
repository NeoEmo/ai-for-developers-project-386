package hexlet.code.app.controller;

import hexlet.code.app.dto.BookingSuccessPage;
import hexlet.code.app.dto.CalendarDayView;
import hexlet.code.app.dto.ErrorPage;
import hexlet.code.app.dto.EventTypePage;
import hexlet.code.app.dto.NewBookingPage;
import hexlet.code.app.dto.SlotStatusView;
import hexlet.code.app.dto.booking.AvailabilityDTO;
import hexlet.code.app.dto.booking.BookingCreateDTO;
import hexlet.code.app.dto.booking.BookingDTO;
import hexlet.code.app.dto.booking.BookingFormDTO;
import hexlet.code.app.dto.booking.SlotDayDTO;
import hexlet.code.app.dto.booking.SlotStatusDTO;
import hexlet.code.app.dto.eventtype.EventTypeDTO;
import hexlet.code.app.exception.InvalidBookingTimeException;
import hexlet.code.app.exception.InvalidRequestException;
import hexlet.code.app.exception.ResourceNotFoundException;
import hexlet.code.app.exception.SlotUnavailableException;
import hexlet.code.app.service.AvailabilityService;
import hexlet.code.app.service.BookingService;
import hexlet.code.app.service.EventTypeService;
import hexlet.code.app.service.ScheduleService;
import hexlet.code.app.utils.FlashUtils;
import hexlet.code.app.utils.NamedRoutes;
import hexlet.code.app.utils.TimeFormatter;
import jakarta.validation.Valid;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/event-types/{id}")
@RequiredArgsConstructor
public class EventTypePageController {
	private static final String NO_SLOTS_LABEL = "Нет слотов на этот день";
	private final EventTypeService eventTypeService;
	private final AvailabilityService availabilityService;
	private final BookingService bookingService;
	private final ScheduleService scheduleService;
	private final TimeFormatter timeFormatter;

	@GetMapping
	public String show(
			@PathVariable Long id,
			@RequestParam(required = false) String month,
			@RequestParam(required = false) String date,
			@RequestParam(required = false) String start,
			Model model
	) {
		EventTypeDTO eventType = eventTypeService.get(id);
		AvailabilityDTO availability = availabilityService.getAvailability(id);
		Map<LocalDate, Integer> freeCounts = new HashMap<>();
		for (SlotDayDTO day : availability.getDays()) {
			freeCounts.put(day.getDate(), day.getSlots().size());
		}

		LocalDate selectedDate = parseDate(date);
		if (selectedDate != null
				&& (!scheduleService.isWithinWindow(selectedDate) || !freeCounts.containsKey(selectedDate))) {
			selectedDate = null;
		}

		Instant requestedStart = parseInstant(start);
		if (selectedDate == null && requestedStart != null) {
			LocalDate startDate = timeFormatter.toLocalDate(requestedStart);
			if (scheduleService.isWithinWindow(startDate)) {
				selectedDate = startDate;
			}
		}

		YearMonth displayMonth = parseMonth(month);
		if (displayMonth == null) {
			displayMonth = selectedDate != null
					? YearMonth.from(selectedDate)
					: YearMonth.from(availability.getWindowStart());
		}

		List<SlotStatusDTO> daySlots = List.of();
		boolean dateSelected = selectedDate != null;
		int freeCount = 0;
		String dayDurationLabel = NO_SLOTS_LABEL;
		List<SlotStatusView> slotStatuses = new ArrayList<>();
		String selectedTimeLabel = "Время не выбрано";
		String continueUrl = null;
		Instant selectedSlotStart = null;

		if (selectedDate != null) {
			daySlots = availabilityService.getDaySlots(id, selectedDate);
			freeCount = (int) daySlots.stream().filter(SlotStatusDTO::isAvailable).count();
			if (!daySlots.isEmpty()) {
				dayDurationLabel = eventType.getDurationMinutes() + " мин";
			}
			if (requestedStart != null) {
				for (SlotStatusDTO slot : daySlots) {
					if (slot.getStart().equals(requestedStart) && slot.isAvailable()) {
						selectedSlotStart = slot.getStart();
					}
				}
			}
			if (selectedSlotStart != null) {
				selectedTimeLabel = timeFormatter.formatTimeRange(
						selectedSlotStart,
						selectedSlotStart.plus(Duration.ofMinutes(eventType.getDurationMinutes()))
				);
				continueUrl = NamedRoutes.bookPath(id, selectedSlotStart);
			}
			for (SlotStatusDTO slot : daySlots) {
				boolean selected = selectedSlotStart != null && selectedSlotStart.equals(slot.getStart());
				String link = slot.isAvailable()
						? NamedRoutes.eventTypeSlotPath(id, displayMonth, selectedDate, slot.getStart())
						: null;
				slotStatuses.add(
						new SlotStatusView(
								timeFormatter.formatTimeRange(slot.getStart(), slot.getEnd()),
								slot.isAvailable() ? "Свободно" : "Занято",
								link,
								slot.isAvailable(),
								selected
						)
				);
			}
		}

		List<CalendarDayView> days = buildCalendarDays(id, displayMonth, selectedDate, freeCounts);
		String selectedDateLabel =
				selectedDate != null ? timeFormatter.formatLongDate(selectedDate) : "Дата не выбрана";
		EventTypePage page = new EventTypePage(
				eventType,
				timeFormatter.formatMonth(displayMonth),
				NamedRoutes.eventTypeMonthPath(id, displayMonth.minusMonths(1)),
				NamedRoutes.eventTypeMonthPath(id, displayMonth.plusMonths(1)),
				days,
				selectedDateLabel,
				selectedTimeLabel,
				freeCount,
				dayDurationLabel,
				dateSelected,
				slotStatuses,
				continueUrl
		);
		page.setActiveNav("booking");
		FlashUtils.applyFlash(model, page);
		model.addAttribute("page", page);
		return "event-types/show";
	}

	@GetMapping("/book")
	public String bookingForm(
			@PathVariable Long id,
			@RequestParam(required = false) String start,
			Model model,
			CsrfToken csrfToken,
			RedirectAttributes redirectAttributes
	) {
		EventTypeDTO eventType = eventTypeService.get(id);
		Instant startInstant = parseInstant(start);
		BookingSlotInfo slotInfo = findSlotInfo(eventType, startInstant);
		if (slotInfo == null || !slotInfo.available()) {
			redirectAttributes.addFlashAttribute(
					"flash",
					"Выбранное время недоступно. Выберите другой свободный слот."
			);
			redirectAttributes.addFlashAttribute("flashType", "error");
			return "redirect:" + calendarPath(id, startInstant);
		}
		NewBookingPage page = buildBookingPage(eventType, slotInfo, startInstant, "", "", List.of());
		page.setActiveNav("booking");
		model.addAttribute("page", page);
		model.addAttribute("csrfToken", csrfToken.getToken());
		return "bookings/new";
	}

	@PostMapping("/book")
	public ModelAndView book(
			@PathVariable Long id,
			@Valid @ModelAttribute("bookingForm") BookingFormDTO form,
			BindingResult bindingResult,
			CsrfToken csrfToken
	) {
		EventTypeDTO eventType = eventTypeService.get(id);
		Instant start = parseInstant(form.getStart());
		if (start == null) {
			return errorPage(
					HttpStatus.BAD_REQUEST,
					"Некорректное время бронирования. Выберите слот заново.",
					NamedRoutes.eventTypePath(id)
			);
		}
		BookingSlotInfo slotInfo = findSlotInfo(eventType, start);
		if (slotInfo == null) {
			return errorPage(
					HttpStatus.BAD_REQUEST,
					"Выбранное время вне доступного расписания. Выберите другой слот.",
					calendarPath(id, start)
			);
		}
		if (!slotInfo.available()) {
			return errorPage(
					HttpStatus.CONFLICT,
					"Это время уже занято. Выберите другое время.",
					NamedRoutes.eventTypePagePath(id, YearMonth.from(slotInfo.date()), slotInfo.date(), null)
			);
		}
		if (bindingResult.hasErrors()) {
			List<String> errors = collectErrors(bindingResult);
			NewBookingPage page =
					buildBookingPage(eventType, slotInfo, start, form.getGuestName(), form.getGuestEmail(), errors);
			page.setActiveNav("booking");
			ModelAndView modelAndView = new ModelAndView("bookings/new");
			modelAndView.addObject("page", page);
			modelAndView.addObject("csrfToken", csrfToken.getToken());
			modelAndView.setStatus(HttpStatus.BAD_REQUEST);
			return modelAndView;
		}
		try {
			BookingDTO booking =
					bookingService.book(id, new BookingCreateDTO(start, form.getGuestName(), form.getGuestEmail()));
			return new ModelAndView("redirect:" + NamedRoutes.bookingSuccessPath(id, booking.getId()));
		} catch (SlotUnavailableException ex) {
			return errorPage(
					HttpStatus.CONFLICT,
					ex.getMessage(),
					NamedRoutes.eventTypePagePath(id, YearMonth.from(slotInfo.date()), slotInfo.date(), null)
			);
		} catch (InvalidBookingTimeException ex) {
			return errorPage(HttpStatus.BAD_REQUEST, ex.getMessage(), calendarPath(id, start));
		} catch (InvalidRequestException ex) {
			return errorPage(HttpStatus.BAD_REQUEST, ex.getMessage(), calendarPath(id, start));
		}
	}

	@GetMapping("/book/success")
	public String bookingSuccess(@PathVariable Long id, @RequestParam Long bookingId, Model model) {
		EventTypeDTO eventType = eventTypeService.get(id);
		BookingDTO booking = bookingService.getById(bookingId);
		if (!eventType.getId().equals(booking.getEventTypeId())) {
			throw new ResourceNotFoundException("Бронирование не найдено: " + bookingId);
		}
		LocalDate date = timeFormatter.toLocalDate(booking.getStart());
		List<SlotStatusDTO> daySlots = availabilityService.getDaySlots(id, date);
		int freeCount = (int) daySlots.stream().filter(SlotStatusDTO::isAvailable).count();
		String dayDurationLabel = daySlots.isEmpty() ? NO_SLOTS_LABEL : eventType.getDurationMinutes()
				+ " мин";
		BookingSuccessPage page = new BookingSuccessPage(
				eventType,
				timeFormatter.formatLongDate(date),
				timeFormatter.formatTimeRange(booking.getStart(), booking.getEnd()),
				freeCount,
				dayDurationLabel,
				NamedRoutes.eventTypePath(id)
		);
		page.setActiveNav("booking");
		FlashUtils.applyFlash(model, page);
		model.addAttribute("page", page);
		return "bookings/success";
	}

	private List<CalendarDayView> buildCalendarDays(
			Long eventTypeId,
			YearMonth month,
			LocalDate selectedDate,
			Map<LocalDate, Integer> freeCounts
	) {
		LocalDate gridStart = month.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		LocalDate gridEnd = month.atEndOfMonth().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
		List<CalendarDayView> days = new ArrayList<>();
		for (LocalDate current = gridStart; !current.isAfter(gridEnd); current = current.plusDays(1)) {
			boolean currentMonth = YearMonth.from(current).equals(month);
			boolean inWindow = freeCounts.containsKey(current);
			boolean workDay = scheduleService.isWorkDay(current);
			int count = freeCounts.getOrDefault(current, 0);
			boolean selectable = currentMonth && inWindow && workDay && count > 0;
			String countLabel = currentMonth && inWindow && workDay ? count + " св." : "";
			String link = selectable ? NamedRoutes.eventTypeDatePath(eventTypeId, month, current) : null;
			days.add(
					new CalendarDayView(
							String.valueOf(current.getDayOfMonth()),
							countLabel,
							link,
							currentMonth,
							selectable,
							current.equals(selectedDate)
					)
			);
		}
		return days;
	}

	private BookingSlotInfo findSlotInfo(EventTypeDTO eventType, Instant start) {
		if (start == null) {
			return null;
		}
		int duration = eventType.getDurationMinutes();
		if (!scheduleService.isValidSlotStart(start, duration)) {
			return null;
		}
		LocalDate date = timeFormatter.toLocalDate(start);
		List<SlotStatusDTO> daySlots = availabilityService.getDaySlots(eventType.getId(), date);
		SlotStatusDTO matching =
				daySlots
			.stream()
		 .filter(slot -> slot.getStart().equals(start))
		 .findFirst()
		 .orElse(null);
		if (matching == null) {
			return null;
		}
		int freeCount = (int) daySlots.stream().filter(SlotStatusDTO::isAvailable).count();
		return new BookingSlotInfo(
				date,
				start,
				start.plus(Duration.ofMinutes(duration)),
				matching.isAvailable(),
				freeCount
		);
	}

	private NewBookingPage buildBookingPage(
			EventTypeDTO eventType,
			BookingSlotInfo slotInfo,
			Instant start,
			String guestName,
			String guestEmail,
			List<String> errors
	) {
		return new NewBookingPage(
				eventType,
				start,
				timeFormatter.formatLongDate(slotInfo.date()),
				timeFormatter.formatTimeRange(slotInfo.start(), slotInfo.end()),
				slotInfo.freeCount(),
				eventType.getDurationMinutes() + " мин",
				NamedRoutes.eventTypePagePath(
						eventType.getId(),
						YearMonth.from(slotInfo.date()),
						slotInfo.date(),
						slotInfo.start()
				),
				guestName,
				guestEmail,
				errors
		);
	}

	private String calendarPath(Long eventTypeId, Instant start) {
		if (start == null) {
			return NamedRoutes.eventTypePath(eventTypeId);
		}
		LocalDate date = timeFormatter.toLocalDate(start);
		if (scheduleService.isWithinWindow(date)) {
			return NamedRoutes.eventTypePagePath(eventTypeId, YearMonth.from(date), date, null);
		}
		return NamedRoutes.eventTypePath(eventTypeId);
	}

	private LocalDate parseDate(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return LocalDate.parse(value.trim());
		} catch (DateTimeParseException ex) {
			return null;
		}
	}

	private YearMonth parseMonth(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return YearMonth.parse(value.trim());
		} catch (DateTimeParseException ex) {
			return null;
		}
	}

	private Instant parseInstant(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return Instant.parse(value.trim());
		} catch (DateTimeParseException ex) {
			return null;
		}
	}

	private List<String> collectErrors(BindingResult bindingResult) {
		return bindingResult
			.getFieldErrors()
		 .stream()
		 .map(error -> error.getDefaultMessage() == null
		 		? "Некорректное значение поля " + error.getField()
		 		: error.getDefaultMessage())
		 .toList();
	}

	private ModelAndView errorPage(HttpStatus status, String message, String backUrl) {
		return errorPage(status, message, backUrl, "Выбрать другое время");
	}

	private ModelAndView errorPage(HttpStatus status, String message, String backUrl, String backLabel) {
		ErrorPage page = new ErrorPage(status.value(), message, backUrl, backLabel);
		ModelAndView modelAndView = new ModelAndView("error/error");
		modelAndView.addObject("page", page);
		modelAndView.setStatus(status);
		return modelAndView;
	}

	private record BookingSlotInfo(
			LocalDate date,
			Instant start,
			Instant end,
			boolean available,
			int freeCount
	) {}
}
