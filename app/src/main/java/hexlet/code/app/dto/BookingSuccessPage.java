package hexlet.code.app.dto;

import hexlet.code.app.dto.eventtype.EventTypeDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookingSuccessPage extends BasePage {
	private final EventTypeDTO eventType;
	private final String selectedDateLabel;
	private final String selectedTimeLabel;
	private final int freeCount;
	private final String dayDurationLabel;
	private final String bookMoreUrl;
}
