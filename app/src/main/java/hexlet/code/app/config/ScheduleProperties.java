package hexlet.code.app.config;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.schedule")
public class ScheduleProperties {

    private String timezone = "Europe/Moscow";
    private List<DayOfWeek> workDays = List.of(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY
    );
    private LocalTime workStart = LocalTime.of(9, 0);
    private LocalTime workEnd = LocalTime.of(18, 0);
    private int stepMinutes = 30;
    private int windowDays = 14;
    private int windowStartOffsetDays = 1;
    private int minDurationMinutes = 30;
    private int maxDurationMinutes = 240;
    private int durationStepMinutes = 30;

    public ZoneId zoneId() {
        return ZoneId.of(timezone);
    }
}
