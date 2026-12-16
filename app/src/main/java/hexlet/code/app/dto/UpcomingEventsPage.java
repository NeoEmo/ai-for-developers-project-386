package hexlet.code.app.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpcomingEventsPage extends BasePage {
	private final List<UpcomingEventView> events;
}
