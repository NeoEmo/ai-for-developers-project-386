package hexlet.code.app.controller;

import hexlet.code.app.dto.HomePage;
import hexlet.code.app.service.EventTypeService;
import hexlet.code.app.utils.FlashUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomePageController {

    private final EventTypeService eventTypeService;

    @GetMapping("/")
    public String index(Model model) {
        HomePage page = new HomePage(eventTypeService.list());
        FlashUtils.applyFlash(model, page);
        model.addAttribute("page", page);
        return "index";
    }
}
