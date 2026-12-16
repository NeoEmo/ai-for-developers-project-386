package hexlet.code.app.controller;

import hexlet.code.app.dto.HomePage;
import hexlet.code.app.utils.FlashUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomePageController {
	@GetMapping("/")
	public String index(Model model) {
		HomePage page = new HomePage();
		FlashUtils.applyFlash(model, page);
		model.addAttribute("page", page);
		return "index";
	}
}
