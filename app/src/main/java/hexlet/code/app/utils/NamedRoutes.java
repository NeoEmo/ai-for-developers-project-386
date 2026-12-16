package hexlet.code.app.utils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public final class NamedRoutes {
	public static final String HOME = "/";
	public static final String EVENT_TYPES = "/event-types";
	public static final String UPCOMING = "/bookings/upcoming";
	public static final String OWNER = "/owner";
	public static final String OWNER_EVENT_TYPES = "/owner/event-types";

	private NamedRoutes() {
	}

	public static String eventTypePath(Long id) {
		return EVENT_TYPES + "/" + id;
	}

	public static String eventTypePagePath(Long id, YearMonth month, LocalDate date, Instant start) {
		List<String> params = new ArrayList<>();
		if (month != null) {
			params.add("month=" + month);
		}
		if (date != null) {
			params.add("date=" + date);
		}
		if (start != null) {
			params.add("start=" + URLEncoder.encode(start.toString(), StandardCharsets.UTF_8));
		}
		if (params.isEmpty()) {
			return eventTypePath(id);
		}
		return eventTypePath(id) + "?" + String.join("&", params);
	}

	public static String eventTypeMonthPath(Long id, YearMonth month) {
		return eventTypePath(id) + "?month=" + month;
	}

	public static String eventTypeDatePath(Long id, YearMonth month, LocalDate date) {
		return eventTypePath(id) + "?month=" + month + "&date=" + date;
	}

	public static String eventTypeSlotPath(Long id, YearMonth month, LocalDate date, Instant start) {
		return eventTypeDatePath(id, month, date)
				+ "&start="
				+ URLEncoder.encode(start.toString(), StandardCharsets.UTF_8);
	}

	public static String bookPostPath(Long eventTypeId) {
		return eventTypePath(eventTypeId) + "/book";
	}

	public static String bookPath(Long eventTypeId, Instant start) {
		return bookPostPath(eventTypeId)
				+ "?start="
				+ URLEncoder.encode(start.toString(), StandardCharsets.UTF_8);
	}

	public static String bookingSuccessPath(Long eventTypeId, Long bookingId) {
		return bookPostPath(eventTypeId) + "/success?bookingId=" + bookingId;
	}
}
