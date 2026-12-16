package hexlet.code.app.dto;

import hexlet.code.app.dto.eventtype.EventTypeDTO;
import java.time.Instant;
import java.util.List;
import lombok.Getter;

@Getter
public class NewBookingPage extends BasePage {

    private final EventTypeDTO eventType;
    private final Instant start;
    private final String slotLabel;
    private final String guestName;
    private final String guestEmail;
    private final List<String> errors;

    public NewBookingPage(EventTypeDTO eventType, Instant start, String slotLabel, String guestName,
            String guestEmail, List<String> errors) {
        this.eventType = eventType;
        this.start = start;
        this.slotLabel = slotLabel;
        this.guestName = guestName == null ? "" : guestName;
        this.guestEmail = guestEmail == null ? "" : guestEmail;
        this.errors = errors;
    }
}
