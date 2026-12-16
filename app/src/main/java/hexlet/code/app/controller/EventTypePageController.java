package hexlet.code.app.controller;

import hexlet.code.app.dto.ErrorPage;
import hexlet.code.app.dto.EventTypePage;
import hexlet.code.app.dto.DayView;
import hexlet.code.app.dto.NewBookingPage;
import hexlet.code.app.dto.SlotView;
import hexlet.code.app.dto.booking.AvailabilityDTO;
import hexlet.code.app.dto.booking.BookingCreateDTO;
import hexlet.code.app.dto.booking.BookingDTO;
import hexlet.code.app.dto.booking.BookingFormDTO;
import hexlet.code.app.dto.booking.SlotDayDTO;
import hexlet.code.app.dto.eventtype.EventTypeDTO;
import hexlet.code.app.exception.InvalidBookingTimeException;
import hexlet.code.app.exception.InvalidRequestException;
import hexlet.code.app.exception.SlotUnavailableException;
import hexlet.code.app.service.AvailabilityService;
import hexlet.code.app.service.BookingService;
import hexlet.code.app.service.EventTypeService;
import hexlet.code.app.service.ScheduleService;
import hexlet.code.app.utils.FlashUtils;
import hexlet.code.app.utils.NamedRoutes;
import hexlet.code.app.utils.TimeFormatter;
import jakarta.validation.Valid;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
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

    private final EventTypeService eventTypeService;
    private final AvailabilityService availabilityService;
    private final BookingService bookingService;
    private final ScheduleService scheduleService;
    private final TimeFormatter timeFormatter;

    @GetMapping
    public String show(@PathVariable Long id, Model model) {
        EventTypeDTO eventType = eventTypeService.get(id);
        AvailabilityDTO availability = availabilityService.getAvailability(id);
        EventTypePage page = buildEventTypePage(eventType, availability);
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
        if (startInstant == null || !isSlotAvailable(eventType, startInstant)) {
            redirectAttributes.addFlashAttribute("flash",
                    "Выбранное время недоступно. Выберите другой свободный слот.");
            redirectAttributes.addFlashAttribute("flashType", "error");
            return "redirect:" + NamedRoutes.eventTypePath(id);
        }
        NewBookingPage page = new NewBookingPage(
                eventType,
                startInstant,
                slotLabel(eventType, startInstant),
                "",
                "",
                List.of()
        );
        model.addAttribute("page", page);
        model.addAttribute("csrfToken", csrfToken.getToken());
        return "bookings/new";
    }

    @PostMapping("/book")
    public ModelAndView book(
            @PathVariable Long id,
            @Valid @ModelAttribute("bookingForm") BookingFormDTO form,
            BindingResult bindingResult,
            CsrfToken csrfToken,
            RedirectAttributes redirectAttributes
    ) {
        EventTypeDTO eventType = eventTypeService.get(id);
        String backUrl = NamedRoutes.eventTypePath(id);
        Instant start = parseInstant(form.getStart());
        if (start == null) {
            return errorPage(HttpStatus.BAD_REQUEST, "Некорректное время записи. Выберите слот заново.", backUrl);
        }
        if (!scheduleService.isValidSlotStart(start, eventType.getDurationMinutes())) {
            return errorPage(HttpStatus.BAD_REQUEST,
                    "Выбранное время вне доступного расписания. Выберите другой слот.", backUrl);
        }
        Instant end = start.plus(Duration.ofMinutes(eventType.getDurationMinutes()));
        if (availabilityService.isSlotOccupied(start, end)) {
            return errorPage(HttpStatus.CONFLICT,
                    "Это время уже занято. Выберите другое время.", backUrl);
        }
        if (bindingResult.hasErrors()) {
            List<String> errors = collectErrors(bindingResult);
            NewBookingPage page = new NewBookingPage(
                    eventType,
                    start,
                    slotLabel(eventType, start),
                    form.getGuestName(),
                    form.getGuestEmail(),
                    errors
            );
            ModelAndView modelAndView = new ModelAndView("bookings/new");
            modelAndView.addObject("page", page);
            modelAndView.addObject("csrfToken", csrfToken.getToken());
            modelAndView.setStatus(HttpStatus.BAD_REQUEST);
            return modelAndView;
        }
        try {
            BookingDTO booking = bookingService.book(id,
                    new BookingCreateDTO(start, form.getGuestName(), form.getGuestEmail()));
            redirectAttributes.addFlashAttribute("flash",
                    "Вы записаны на «" + booking.getEventTypeTitle() + "»: "
                            + timeFormatter.formatSlot(booking.getStart(), booking.getEnd()));
            redirectAttributes.addFlashAttribute("flashType", "success");
            return new ModelAndView("redirect:" + backUrl);
        } catch (SlotUnavailableException ex) {
            return errorPage(HttpStatus.CONFLICT, ex.getMessage(), backUrl);
        } catch (InvalidBookingTimeException ex) {
            return errorPage(HttpStatus.BAD_REQUEST, ex.getMessage(), backUrl);
        } catch (InvalidRequestException ex) {
            return errorPage(HttpStatus.BAD_REQUEST, ex.getMessage(), backUrl);
        }
    }

    private EventTypePage buildEventTypePage(EventTypeDTO eventType, AvailabilityDTO availability) {
        List<DayView> days = new ArrayList<>();
        for (SlotDayDTO day : availability.getDays()) {
            LocalDate date = day.getDate();
            List<SlotView> slots = day.getSlots().stream()
                    .map(slot -> new SlotView(
                            timeFormatter.formatTimeRange(slot.getStart(), slot.getEnd()),
                            NamedRoutes.bookPath(eventType.getId(), slot.getStart())
                    ))
                    .toList();
            days.add(new DayView(
                    date,
                    timeFormatter.formatDate(date),
                    timeFormatter.weekday(date),
                    scheduleService.isWorkDay(date),
                    slots
            ));
        }
        String windowLabel = "с " + timeFormatter.formatDate(availability.getWindowStart())
                + " по " + timeFormatter.formatDate(availability.getWindowEnd().minusDays(1));
        String durationLabel = eventType.getDurationMinutes() + " мин";
        return new EventTypePage(
                eventType,
                durationLabel,
                windowLabel,
                availability.getTimezone(),
                days
        );
    }

    private boolean isSlotAvailable(EventTypeDTO eventType, Instant start) {
        int duration = eventType.getDurationMinutes();
        if (!scheduleService.isValidSlotStart(start, duration)) {
            return false;
        }
        Instant end = start.plus(Duration.ofMinutes(duration));
        return !availabilityService.isSlotOccupied(start, end);
    }

    private String slotLabel(EventTypeDTO eventType, Instant start) {
        Instant end = start.plus(Duration.ofMinutes(eventType.getDurationMinutes()));
        return timeFormatter.formatSlot(start, end);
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
        return bindingResult.getFieldErrors().stream()
                .map(error -> error.getDefaultMessage() == null
                        ? "Некорректное значение поля " + error.getField()
                        : error.getDefaultMessage())
                .collect(Collectors.toList());
    }

    private ModelAndView errorPage(HttpStatus status, String message, String backUrl) {
        ErrorPage page = new ErrorPage(status.value(), message, backUrl, "Выбрать другое время");
        ModelAndView modelAndView = new ModelAndView("error/error");
        modelAndView.addObject("page", page);
        modelAndView.setStatus(status);
        return modelAndView;
    }
}
