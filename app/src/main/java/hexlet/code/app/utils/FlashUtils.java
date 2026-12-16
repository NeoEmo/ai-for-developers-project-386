package hexlet.code.app.utils;

import hexlet.code.app.dto.BasePage;
import org.springframework.ui.Model;

public final class FlashUtils {

    private FlashUtils() {
    }

    public static void applyFlash(Model model, BasePage page) {
        Object flash = model.getAttribute("flash");
        Object flashType = model.getAttribute("flashType");
        if (flash instanceof String value) {
            page.setFlash(value);
        }
        if (flashType instanceof String value) {
            page.setFlashType(value);
        }
    }
}
