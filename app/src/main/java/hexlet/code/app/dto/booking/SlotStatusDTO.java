package hexlet.code.app.dto.booking;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SlotStatusDTO {
	private final Instant start;
	private final Instant end;
	private final boolean available;
}
