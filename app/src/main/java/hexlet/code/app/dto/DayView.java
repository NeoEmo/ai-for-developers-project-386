package hexlet.code.app.dto;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DayView {

    private final LocalDate date;
    private final String dateLabel;
    private final String weekdayLabel;
    private final boolean workDay;
    private final List<SlotView> slots;
}
