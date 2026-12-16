package hexlet.code.app.api.controller;

import hexlet.code.app.dto.booking.BookingDTO;
import hexlet.code.app.service.BookingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping("/upcoming")
    public List<BookingDTO> upcoming() {
        return bookingService.upcoming();
    }
}
