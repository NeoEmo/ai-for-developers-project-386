package hexlet.code.app.dto;

import hexlet.code.app.dto.eventtype.EventTypeDTO;
import java.util.List;
import lombok.Getter;

@Getter
public class OwnerPage extends BasePage {

    private final List<EventTypeDTO> eventTypes;
    private final List<BookingView> upcomingBookings;
    private final String formTitle;
    private final String formDescription;
    private final String formDuration;
    private final List<String> errors;

    public OwnerPage(List<EventTypeDTO> eventTypes, List<BookingView> upcomingBookings, String formTitle,
            String formDescription, String formDuration, List<String> errors) {
        this.eventTypes = eventTypes;
        this.upcomingBookings = upcomingBookings;
        this.formTitle = formTitle == null ? "" : formTitle;
        this.formDescription = formDescription == null ? "" : formDescription;
        this.formDuration = formDuration == null ? "" : formDuration;
        this.errors = errors;
    }
}
