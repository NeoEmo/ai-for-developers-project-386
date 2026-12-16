package hexlet.code.app.controller;

import hexlet.code.app.dto.BookingView;
import hexlet.code.app.dto.OwnerPage;
import hexlet.code.app.dto.eventtype.EventTypeCreateDTO;
import hexlet.code.app.exception.InvalidRequestException;
import hexlet.code.app.service.BookingService;
import hexlet.code.app.service.EventTypeService;
import hexlet.code.app.utils.FlashUtils;
import hexlet.code.app.utils.NamedRoutes;
import hexlet.code.app.utils.TimeFormatter;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/owner")
@RequiredArgsConstructor
public class OwnerPageController {

    private final EventTypeService eventTypeService;
    private final BookingService bookingService;
    private final TimeFormatter timeFormatter;

    @GetMapping
    public String index(Model model, CsrfToken csrfToken) {
        OwnerPage page = buildPage("", "", "", List.of());
        FlashUtils.applyFlash(model, page);
        model.addAttribute("page", page);
        model.addAttribute("csrfToken", csrfToken.getToken());
        return "owner/index";
    }

    @PostMapping("/event-types")
    public ModelAndView create(
            @Valid @ModelAttribute("eventTypeForm") EventTypeCreateDTO form,
            BindingResult bindingResult,
            CsrfToken csrfToken,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage() == null
                            ? "Некорректное значение поля " + error.getField()
                            : error.getDefaultMessage())
                    .collect(Collectors.toList());
            return ownerView(form, errors, csrfToken);
        }
        try {
            eventTypeService.create(form);
        } catch (InvalidRequestException ex) {
            return ownerView(form, List.of(ex.getMessage()), csrfToken);
        }
        redirectAttributes.addFlashAttribute("flash", "Тип встречи создан");
        redirectAttributes.addFlashAttribute("flashType", "success");
        return new ModelAndView("redirect:" + NamedRoutes.OWNER);
    }

    private ModelAndView ownerView(EventTypeCreateDTO form, List<String> errors, CsrfToken csrfToken) {
        String title = form.getTitle() == null ? "" : form.getTitle();
        String description = form.getDescription() == null ? "" : form.getDescription();
        String duration = form.getDurationMinutes() == null ? "" : form.getDurationMinutes().toString();
        OwnerPage page = buildPage(title, description, duration, errors);
        ModelAndView modelAndView = new ModelAndView("owner/index");
        modelAndView.addObject("page", page);
        modelAndView.addObject("csrfToken", csrfToken.getToken());
        modelAndView.setStatus(HttpStatus.BAD_REQUEST);
        return modelAndView;
    }

    private OwnerPage buildPage(String title, String description, String duration, List<String> errors) {
        List<BookingView> upcoming = bookingService.upcoming().stream()
                .map(booking -> new BookingView(
                        booking.getEventTypeTitle(),
                        timeFormatter.formatSlot(booking.getStart(), booking.getEnd()),
                        booking.getGuestName(),
                        booking.getGuestEmail()
                ))
                .toList();
        return new OwnerPage(eventTypeService.list(), upcoming, title, description, duration, errors);
    }
}
