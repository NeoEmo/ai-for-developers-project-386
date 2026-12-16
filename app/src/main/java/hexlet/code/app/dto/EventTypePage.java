package hexlet.code.app.dto;

import hexlet.code.app.dto.eventtype.EventTypeDTO;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EventTypePage extends BasePage {

    private final EventTypeDTO eventType;
    private final String durationLabel;
    private final String windowLabel;
    private final String timezone;
    private final List<DayView> days;
}
