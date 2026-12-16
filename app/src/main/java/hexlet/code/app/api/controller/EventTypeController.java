package hexlet.code.app.api.controller;

import hexlet.code.app.dto.booking.AvailabilityDTO;
import hexlet.code.app.dto.booking.BookingCreateDTO;
import hexlet.code.app.dto.booking.BookingDTO;
import hexlet.code.app.dto.eventtype.EventTypeCreateDTO;
import hexlet.code.app.dto.eventtype.EventTypeDTO;
import hexlet.code.app.service.AvailabilityService;
import hexlet.code.app.service.BookingService;
import hexlet.code.app.service.EventTypeService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/event-types")
@RequiredArgsConstructor
public class EventTypeController {

    private final EventTypeService eventTypeService;
    private final AvailabilityService availabilityService;
    private final BookingService bookingService;

    @GetMapping
    public List<EventTypeDTO> list() {
        return eventTypeService.list();
    }

    @PostMapping
    public ResponseEntity<EventTypeDTO> create(@Valid @RequestBody EventTypeCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventTypeService.create(dto));
    }

    @GetMapping("/{id}")
    public EventTypeDTO read(@PathVariable Long id) {
        return eventTypeService.get(id);
    }

    @GetMapping("/{id}/slots")
    public AvailabilityDTO slots(@PathVariable Long id) {
        return availabilityService.getAvailability(id);
    }

    @PostMapping("/{id}/bookings")
    public ResponseEntity<BookingDTO> book(@PathVariable Long id, @Valid @RequestBody BookingCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.book(id, dto));
    }
}
