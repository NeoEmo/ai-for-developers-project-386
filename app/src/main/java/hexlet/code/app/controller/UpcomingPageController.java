package hexlet.code.app.controller;

import hexlet.code.app.dto.UpcomingEventView;
import hexlet.code.app.dto.UpcomingEventsPage;
import hexlet.code.app.service.BookingService;
import hexlet.code.app.utils.FlashUtils;
import hexlet.code.app.utils.TimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/bookings/upcoming")
@RequiredArgsConstructor
public class UpcomingPageController {
	private final BookingService bookingService;
	private final TimeFormatter timeFormatter;

	@GetMapping
	public String upcoming(Model model) {
		List<UpcomingEventView> events = bookingService
			.upcoming()
		 .stream()
		 .map(booking -> new UpcomingEventView(
				 booking.getGuestName(),
				 booking.getGuestEmail(),
				 timeFormatter.formatUpcomingSlot(booking.getStart()),
				 timeFormatter.formatCreated(booking.getCreatedAt())
		 ))
		 .toList();
		UpcomingEventsPage page = new UpcomingEventsPage(events);
		page.setActiveNav("upcoming");
		FlashUtils.applyFlash(model, page);
		model.addAttribute("page", page);
		return "bookings/upcoming";
	}
}
