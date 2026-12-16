package hexlet.code.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SlotStatusView {
	private final String timeLabel;
	private final String statusLabel;
	private final String link;
	private final boolean available;
	private final boolean selected;
}
