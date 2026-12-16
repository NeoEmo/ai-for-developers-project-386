package hexlet.code.app.utils;

import hexlet.code.app.config.ScheduleProperties;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component
public class TimeFormatter {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final ZoneId zone;

    public TimeFormatter(ScheduleProperties properties) {
        this.zone = properties.zoneId();
    }

    public String formatDate(LocalDate date) {
        return DATE.format(date);
    }

    public String formatDateTime(Instant instant) {
        return DATE_TIME.format(instant.atZone(zone));
    }

    public String formatTimeRange(Instant start, Instant end) {
        return TIME.format(start.atZone(zone)) + "–" + TIME.format(end.atZone(zone));
    }

    public String formatSlot(Instant start, Instant end) {
        return DATE.format(start.atZone(zone)) + ", " + formatTimeRange(start, end);
    }

    public LocalDate toLocalDate(Instant instant) {
        return instant.atZone(zone).toLocalDate();
    }

    public String weekday(LocalDate date) {
        return switch (date.getDayOfWeek()) {
            case MONDAY -> "Пн";
            case TUESDAY -> "Вт";
            case WEDNESDAY -> "Ср";
            case THURSDAY -> "Чт";
            case FRIDAY -> "Пт";
            case SATURDAY -> "Сб";
            case SUNDAY -> "Вс";
        };
    }
}
