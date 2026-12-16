package hexlet.code.app.controller;

import hexlet.code.app.dto.EventTypesPage;
import hexlet.code.app.dto.eventtype.EventTypeDTO;
import hexlet.code.app.service.EventTypeService;
import hexlet.code.app.utils.FlashUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/event-types")
@RequiredArgsConstructor
public class EventTypesPageController {
	private final EventTypeService eventTypeService;

	@GetMapping
	public String index(Model model) {
		List<EventTypeDTO> eventTypes = eventTypeService.list();
		EventTypesPage page = new EventTypesPage(eventTypes);
		page.setActiveNav("booking");
		FlashUtils.applyFlash(model, page);
		model.addAttribute("page", page);
		return "event-types/index";
	}
}
