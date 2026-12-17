package hexlet.code.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CalendarDayView {
	private final String dayLabel;
	private final String countLabel;
	private final String link;
	private final boolean currentMonth;
	private final boolean selectable;
	private final boolean selected;
}
