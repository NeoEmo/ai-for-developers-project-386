package hexlet.code.app.mapper;

import hexlet.code.app.dto.booking.BookingDTO;
import hexlet.code.app.model.Booking;
import hexlet.code.app.model.EventType;

public final class BookingMapper {

    private BookingMapper() {
    }

    public static BookingDTO toDto(Booking booking) {
        EventType eventType = booking.getEventType();
        return new BookingDTO(
                booking.getId(),
                eventType.getId(),
                eventType.getTitle(),
                booking.getStartAt(),
                booking.getEndAt(),
                booking.getGuestName(),
                booking.getGuestEmail(),
                booking.getCreatedAt()
        );
    }
}
