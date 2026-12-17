package hexlet.code.app.utils;

import hexlet.code.app.config.ScheduleProperties;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class TimeFormatterTest {
	private final TimeFormatter timeFormatter = new TimeFormatter(new ScheduleProperties());

	@Test
	void formatsDatesAndTimesInOwnerTimezone() {
		Assertions.assertThat(timeFormatter.formatDate(LocalDate.of(2026, 12, 17))).isEqualTo("17.12.2026");
		Assertions
			.assertThat(timeFormatter.formatLongDate(LocalDate.of(2026, 12, 17)))
		 .isEqualTo("четверг, 17 декабря");
		Assertions.assertThat(timeFormatter.formatMonth(YearMonth.of(2026, 12))).isEqualTo("декабрь 2026 г.");
		Assertions
			.assertThat(timeFormatter.toLocalDate(Instant.parse("2026-12-17T06:00:00Z")))
		 .isEqualTo(LocalDate.of(2026, 12, 17));
	}

	@Test
	void formatsSlotRangesAndUpcomingLabels() {
		Instant start = Instant.parse("2026-12-17T06:00:00Z");
		Instant end = Instant.parse("2026-12-17T06:30:00Z");
		Instant createdAt = Instant.parse("2026-12-16T10:00:00Z");

		Assertions.assertThat(timeFormatter.formatTimeRange(start, end)).isEqualTo("09:00 - 09:30");
		Assertions.assertThat(timeFormatter.formatSlot(start, end)).isEqualTo("17.12.2026, 09:00 - 09:30");
		Assertions.assertThat(timeFormatter.formatUpcomingSlot(start)).isEqualTo("2026-12-17-09:00");
		Assertions.assertThat(timeFormatter.formatCreated(createdAt)).isEqualTo("16.12.2026, 13:00");
	}
}
