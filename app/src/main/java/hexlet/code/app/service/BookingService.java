package hexlet.code.app.service;

import hexlet.code.app.dto.booking.BookingCreateDTO;
import hexlet.code.app.dto.booking.BookingDTO;
import hexlet.code.app.exception.InvalidBookingTimeException;
import hexlet.code.app.exception.InvalidRequestException;
import hexlet.code.app.exception.ResourceNotFoundException;
import hexlet.code.app.exception.SlotUnavailableException;
import hexlet.code.app.mapper.BookingMapper;
import hexlet.code.app.model.Booking;
import hexlet.code.app.model.EventType;
import hexlet.code.app.repository.BookingRepository;
import hexlet.code.app.repository.EventTypeRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class BookingService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final EventTypeRepository eventTypeRepository;
    private final BookingRepository bookingRepository;
    private final ScheduleService scheduleService;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;
    private final ReentrantLock bookingLock = new ReentrantLock();

    public BookingDTO book(Long eventTypeId, BookingCreateDTO dto) {
        if (dto == null) {
            throw new InvalidRequestException("Тело запроса обязательно");
        }
        String guestName = dto.getGuestName() == null ? "" : dto.getGuestName().trim();
        if (guestName.isEmpty() || guestName.length() > 200) {
            throw new InvalidRequestException("Имя должно содержать от 1 до 200 символов");
        }
        String guestEmail = dto.getGuestEmail() == null ? "" : dto.getGuestEmail().trim();
        if (guestEmail.isEmpty() || guestEmail.length() > 254 || !EMAIL_PATTERN.matcher(guestEmail).matches()) {
            throw new InvalidRequestException("Укажите корректный email");
        }
        Instant start = dto.getStart();
        if (start == null) {
            throw new InvalidRequestException("Укажите время начала встречи");
        }

        bookingLock.lock();
        try {
            return transactionTemplate.execute(status ->
                    bookInTransaction(eventTypeId, start, guestName, guestEmail));
        } finally {
            bookingLock.unlock();
        }
    }

    private BookingDTO bookInTransaction(Long eventTypeId, Instant start, String guestName, String guestEmail) {
        EventType eventType = eventTypeRepository.findById(eventTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("Тип встречи не найден: " + eventTypeId));
        int duration = eventType.getDurationMinutes();
        scheduleService.validateDuration(duration);
        if (!scheduleService.isValidSlotStart(start, duration)) {
            throw new InvalidBookingTimeException(
                    "Выбранное время вне доступного расписания. Выберите другой слот."
            );
        }
        Instant end = start.plus(Duration.ofMinutes(duration));
        if (bookingRepository.existsByStartAtLessThanAndEndAtGreaterThan(end, start)) {
            throw new SlotUnavailableException("Это время уже занято. Выберите другое время.");
        }
        Booking booking = new Booking(eventType, start, end, guestName, guestEmail, clock.instant());
        Booking saved = bookingRepository.saveAndFlush(booking);
        return BookingMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<BookingDTO> upcoming() {
        return bookingRepository.findUpcoming(clock.instant()).stream()
                .map(BookingMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isSlotFree(Instant start, Instant end) {
        return !bookingRepository.existsByStartAtLessThanAndEndAtGreaterThan(end, start);
    }
}
