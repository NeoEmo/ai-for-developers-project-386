package hexlet.code.app.service;

import hexlet.code.app.config.ScheduleProperties;
import hexlet.code.app.exception.InvalidRequestException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleProperties properties;
    private final Clock clock;

    public ZoneId zoneId() {
        return properties.zoneId();
    }

    public Instant now() {
        return clock.instant();
    }

    public LocalDate today() {
        return now().atZone(zoneId()).toLocalDate();
    }

    public LocalDate windowStart() {
        return today().plusDays(properties.getWindowStartOffsetDays());
    }

    public LocalDate windowEnd() {
        return windowStart().plusDays(properties.getWindowDays());
    }

    public List<LocalDate> windowDates() {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate start = windowStart();
        LocalDate end = windowEnd();
        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {
            dates.add(date);
        }
        return dates;
    }

    public boolean isWorkDay(LocalDate date) {
        return properties.getWorkDays().contains(date.getDayOfWeek());
    }

    public Instant dayStart(LocalDate date) {
        return date.atTime(properties.getWorkStart()).atZone(zoneId()).toInstant();
    }

    public Instant dayEnd(LocalDate date) {
        return date.atTime(properties.getWorkEnd()).atZone(zoneId()).toInstant();
    }

    public Instant startOfDay(LocalDate date) {
        return date.atStartOfDay(zoneId()).toInstant();
    }

    public List<Instant> candidateStarts(LocalDate date, int durationMinutes) {
        if (!isWorkDay(date) || durationMinutes <= 0) {
            return List.of();
        }
        List<Instant> starts = new ArrayList<>();
        ZonedDateTime dayEndZdt = date.atTime(properties.getWorkEnd()).atZone(zoneId());
        ZonedDateTime cursor = date.atTime(properties.getWorkStart()).atZone(zoneId());
        while (!cursor.plusMinutes(durationMinutes).isAfter(dayEndZdt)) {
            starts.add(cursor.toInstant());
            cursor = cursor.plusMinutes(properties.getStepMinutes());
        }
        return starts;
    }

    public boolean isValidSlotStart(Instant start, int durationMinutes) {
        if (start == null || durationMinutes <= 0) {
            return false;
        }
        LocalDate date = start.atZone(zoneId()).toLocalDate();
        if (!isWithinWindow(date) || !isWorkDay(date)) {
            return false;
        }
        Instant dayStart = dayStart(date);
        Instant dayEnd = dayEnd(date);
        if (start.getNano() != 0 || start.isBefore(dayStart) || start.isBefore(now())) {
            return false;
        }
        long secondsFromStart = Duration.between(dayStart, start).getSeconds();
        long stepSeconds = properties.getStepMinutes() * 60L;
        if (secondsFromStart < 0 || secondsFromStart % stepSeconds != 0) {
            return false;
        }
        Instant end = start.plusSeconds(durationMinutes * 60L);
        return !end.isAfter(dayEnd);
    }

    public boolean isWithinWindow(LocalDate date) {
        return !date.isBefore(windowStart()) && date.isBefore(windowEnd());
    }

    public void validateDuration(Integer durationMinutes) {
        if (durationMinutes == null) {
            throw new InvalidRequestException("Укажите длительность встречи");
        }
        int min = properties.getMinDurationMinutes();
        int max = properties.getMaxDurationMinutes();
        int step = properties.getDurationStepMinutes();
        if (durationMinutes < min || durationMinutes > max || durationMinutes % step != 0) {
            throw new InvalidRequestException(
                    "Длительность встречи должна быть от " + min + " до " + max + " минут и кратна " + step
            );
        }
    }
}
