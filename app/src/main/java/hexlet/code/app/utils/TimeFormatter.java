package hexlet.code.app.utils;

import hexlet.code.app.config.ScheduleProperties;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class TimeFormatter {
	private static final Locale RU = Locale.forLanguageTag("ru");
	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy", RU);
	private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM", RU);
	private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("LLLL yyyy 'г.'", RU);
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm", RU);
	private static final DateTimeFormatter UPCOMING_SLOT =
			DateTimeFormatter.ofPattern("yyyy-MM-dd-HH:mm", RU);
	private static final DateTimeFormatter CREATED_AT = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm", RU);
	private final ZoneId zone;

	public TimeFormatter(ScheduleProperties properties) {
		this.zone = properties.zoneId();
	}

	public String formatDate(LocalDate date) {
		return DATE.format(date);
	}

	public String formatLongDate(LocalDate date) {
		return LONG_DATE.format(date);
	}

	public String formatMonth(YearMonth month) {
		return MONTH.format(month);
	}

	public String formatTimeRange(Instant start, Instant end) {
		return TIME.format(start.atZone(zone)) + " - " + TIME.format(end.atZone(zone));
	}

	public String formatSlot(Instant start, Instant end) {
		return formatDate(toLocalDate(start)) + ", " + formatTimeRange(start, end);
	}

	public String formatUpcomingSlot(Instant start) {
		return UPCOMING_SLOT.format(start.atZone(zone));
	}

	public String formatCreated(Instant createdAt) {
		return CREATED_AT.format(createdAt.atZone(zone));
	}

	public LocalDate toLocalDate(Instant instant) {
		return instant.atZone(zone).toLocalDate();
	}
}
