package hexlet.code.app.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class NamedRoutesTest {
	@Test
	void buildsPublicAndBookingRoutes() {
		Instant start = Instant.parse("2026-12-17T06:00:00Z");

		Assertions.assertThat(NamedRoutes.EVENT_TYPES).isEqualTo("/event-types");
		Assertions.assertThat(NamedRoutes.eventTypePath(1L)).isEqualTo("/event-types/1");
		Assertions.assertThat(NamedRoutes.eventTypePagePath(1L, null, null, null)).isEqualTo("/event-types/1");
		Assertions
			.assertThat(NamedRoutes.eventTypePagePath(
				 1L,
				 YearMonth.of(2026, 12),
				 LocalDate.of(2026, 12, 17),
				 start
		 ))
		 .isEqualTo("/event-types/1?month=2026-12&date=2026-12-17" + "&start=2026-12-17T06%3A00%3A00Z");
		Assertions
			.assertThat(NamedRoutes.eventTypeMonthPath(1L, YearMonth.of(2026, 12)))
		 .isEqualTo("/event-types/1?month=2026-12");
		Assertions
			.assertThat(NamedRoutes.eventTypeDatePath(1L, YearMonth.of(2026, 12), LocalDate.of(2026, 12, 17)))
		 .isEqualTo("/event-types/1?month=2026-12&date=2026-12-17");
		Assertions
			.assertThat(NamedRoutes.eventTypeSlotPath(
				 1L,
				 YearMonth.of(2026, 12),
				 LocalDate.of(2026, 12, 17),
				 start
		 ))
		 .isEqualTo("/event-types/1?month=2026-12&date=2026-12-17" + "&start=2026-12-17T06%3A00%3A00Z");
		Assertions
			.assertThat(NamedRoutes.bookPath(1L, start))
		 .isEqualTo("/event-types/1/book?start=2026-12-17T06%3A00%3A00Z");
		Assertions
			.assertThat(NamedRoutes.bookingSuccessPath(1L, 5L))
		 .isEqualTo("/event-types/1/book/success?bookingId=5");
		Assertions.assertThat(NamedRoutes.UPCOMING).isEqualTo("/bookings/upcoming");
	}
}
