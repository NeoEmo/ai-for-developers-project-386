package hexlet.code.app.dto.booking;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AvailabilityDTO {

    private final Long eventTypeId;
    private final String timezone;
    private final LocalDate windowStart;
    private final LocalDate windowEnd;
    private final int stepMinutes;
    private final List<SlotDayDTO> days;
}
