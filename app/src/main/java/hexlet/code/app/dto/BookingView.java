package hexlet.code.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookingView {

    private final String eventTypeTitle;
    private final String slotLabel;
    private final String guestName;
    private final String guestEmail;
}
