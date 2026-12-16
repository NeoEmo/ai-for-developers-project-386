package hexlet.code.app.dto;

import hexlet.code.app.dto.eventtype.EventTypeDTO;
import java.util.List;
import lombok.Getter;

@Getter
public class EventTypePage extends BasePage {
	private final EventTypeDTO eventType;
	private final String monthLabel;
	private final String prevMonthLink;
	private final String nextMonthLink;
	private final List<CalendarDayView> days;
	private final String selectedDateLabel;
	private final String selectedTimeLabel;
	private final int freeCount;
	private final String dayDurationLabel;
	private final boolean dateSelected;
	private final List<SlotStatusView> slotStatuses;
	private final String continueUrl;

	public EventTypePage(
			EventTypeDTO eventType,
			String monthLabel,
			String prevMonthLink,
			String nextMonthLink,
			List<CalendarDayView> days,
			String selectedDateLabel,
			String selectedTimeLabel,
			int freeCount,
			String dayDurationLabel,
			boolean dateSelected,
			List<SlotStatusView> slotStatuses,
			String continueUrl
	) {
		this.eventType = eventType;
		this.monthLabel = monthLabel;
		this.prevMonthLink = prevMonthLink;
		this.nextMonthLink = nextMonthLink;
		this.days = days;
		this.selectedDateLabel = selectedDateLabel;
		this.selectedTimeLabel = selectedTimeLabel;
		this.freeCount = freeCount;
		this.dayDurationLabel = dayDurationLabel;
		this.dateSelected = dateSelected;
		this.slotStatuses = slotStatuses;
		this.continueUrl = continueUrl;
	}
}
