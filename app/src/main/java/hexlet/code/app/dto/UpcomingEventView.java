package hexlet.code.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpcomingEventView {
	private final String guestName;
	private final String guestEmail;
	private final String slotText;
	private final String createdText;
}
