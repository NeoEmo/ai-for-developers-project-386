package hexlet.code.app.handler;

import hexlet.code.app.dto.ErrorPage;
import hexlet.code.app.exception.ResourceNotFoundException;
import hexlet.code.app.utils.NamedRoutes;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice(basePackages = "hexlet.code.app.controller")
public class PageExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleNotFound(ResourceNotFoundException ex) {
        ErrorPage page = new ErrorPage(404, "Страница не найдена", NamedRoutes.HOME, "На главную");
        ModelAndView modelAndView = new ModelAndView("error/error");
        modelAndView.addObject("page", page);
        modelAndView.setStatus(HttpStatus.NOT_FOUND);
        return modelAndView;
    }
}
