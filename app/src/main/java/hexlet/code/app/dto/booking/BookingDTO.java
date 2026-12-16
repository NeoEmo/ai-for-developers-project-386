package hexlet.code.app.dto.booking;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookingDTO {

    private final Long id;
    private final Long eventTypeId;
    private final String eventTypeTitle;
    private final Instant start;
    private final Instant end;
    private final String guestName;
    private final String guestEmail;
    private final Instant createdAt;
}
