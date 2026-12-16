package hexlet.code.app.dto;

import hexlet.code.app.dto.eventtype.EventTypeDTO;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EventTypesPage extends BasePage {
	private final List<EventTypeDTO> eventTypes;
}
