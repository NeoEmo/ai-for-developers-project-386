package hexlet.code.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import hexlet.code.app.config.ScheduleProperties;
import hexlet.code.app.exception.InvalidRequestException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScheduleServiceTest {

    private static final Instant BASE = Instant.parse("2026-12-16T10:00:00Z");

    private ScheduleService schedule;

    @BeforeEach
    void setUp() {
        schedule = new ScheduleService(new ScheduleProperties(), Clock.fixed(BASE, ZoneOffset.UTC));
    }

    @Test
    void windowStartsTomorrowAndCovers14Days() {
        assertThat(schedule.today()).isEqualTo(LocalDate.of(2026, 12, 16));
        assertThat(schedule.windowStart()).isEqualTo(LocalDate.of(2026, 12, 17));
        assertThat(schedule.windowEnd()).isEqualTo(LocalDate.of(2026, 12, 31));

        List<LocalDate> dates = schedule.windowDates();
        assertThat(dates).hasSize(14);
        assertThat(dates.getFirst()).isEqualTo(LocalDate.of(2026, 12, 17));
        assertThat(dates.getLast()).isEqualTo(LocalDate.of(2026, 12, 30));
    }

    @Test
    void windowUsesOwnerTimezone() {
        Clock lateUtcClock = Clock.fixed(Instant.parse("2026-12-16T22:30:00Z"), ZoneOffset.UTC);
        ScheduleService moscowSchedule = new ScheduleService(new ScheduleProperties(), lateUtcClock);

        assertThat(moscowSchedule.today()).isEqualTo(LocalDate.of(2026, 12, 17));
        assertThat(moscowSchedule.windowStart()).isEqualTo(LocalDate.of(2026, 12, 18));
    }

    @Test
    void workDaysAreMondayToFriday() {
        assertThat(schedule.isWorkDay(LocalDate.of(2026, 12, 17))).isTrue();
        assertThat(schedule.isWorkDay(LocalDate.of(2026, 12, 18))).isTrue();
        assertThat(schedule.isWorkDay(LocalDate.of(2026, 12, 19))).isFalse();
        assertThat(schedule.isWorkDay(LocalDate.of(2026, 12, 20))).isFalse();
        assertThat(schedule.isWorkDay(LocalDate.of(2026, 12, 21))).isTrue();
    }

    @Test
    void generatesHalfHourStartsInsideWorkingHours() {
        LocalDate date = LocalDate.of(2026, 12, 17);
        List<Instant> starts = schedule.candidateStarts(date, 30);

        assertThat(starts).hasSize(18);
        assertThat(starts.getFirst()).isEqualTo(Instant.parse("2026-12-17T06:00:00Z"));
        assertThat(starts.getLast()).isEqualTo(Instant.parse("2026-12-17T14:30:00Z"));
        assertThat(starts).allSatisfy(start ->
                assertThat(start.plus(Duration.ofMinutes(30)))
                        .isBeforeOrEqualTo(Instant.parse("2026-12-17T15:00:00Z")));
    }

    @Test
    void longDurationSlotsMustFitBeforeEndOfWorkDay() {
        LocalDate date = LocalDate.of(2026, 12, 17);
        List<Instant> starts = schedule.candidateStarts(date, 240);

        assertThat(starts).hasSize(11);
        assertThat(starts.getFirst()).isEqualTo(Instant.parse("2026-12-17T06:00:00Z"));
        assertThat(starts.getLast()).isEqualTo(Instant.parse("2026-12-17T11:00:00Z"));
        assertThat(starts.getLast().plus(Duration.ofMinutes(240)))
                .isEqualTo(Instant.parse("2026-12-17T15:00:00Z"));
    }

    @Test
    void weekendHasNoCandidateStarts() {
        assertThat(schedule.candidateStarts(LocalDate.of(2026, 12, 19), 60)).isEmpty();
    }

    @Test
    void validatesSlotStartAgainstRules() {
        Instant validStart = Instant.parse("2026-12-17T06:00:00Z");

        assertThat(schedule.isValidSlotStart(validStart, 30)).isTrue();
        assertThat(schedule.isValidSlotStart(validStart, 240)).isTrue();
        assertThat(schedule.isValidSlotStart(validStart, 600)).isFalse();
        assertThat(schedule.isValidSlotStart(Instant.parse("2026-12-17T06:15:00Z"), 30)).isFalse();
        assertThat(schedule.isValidSlotStart(Instant.parse("2026-12-17T14:30:00Z"), 60)).isFalse();
        assertThat(schedule.isValidSlotStart(Instant.parse("2026-12-17T11:00:00Z"), 240)).isTrue();
        assertThat(schedule.isValidSlotStart(Instant.parse("2026-12-19T06:00:00Z"), 30)).isFalse();
        assertThat(schedule.isValidSlotStart(Instant.parse("2026-12-16T06:00:00Z"), 30)).isFalse();
        assertThat(schedule.isValidSlotStart(Instant.parse("2026-12-31T06:00:00Z"), 30)).isFalse();
    }

    @Test
    void validatesDuration() {
        assertThat(schedule.isWithinWindow(LocalDate.of(2026, 12, 17))).isTrue();
        assertThat(schedule.isWithinWindow(LocalDate.of(2026, 12, 30))).isTrue();
        assertThat(schedule.isWithinWindow(LocalDate.of(2026, 12, 31))).isFalse();

        schedule.validateDuration(30);
        schedule.validateDuration(240);

        assertThatThrownBy(() -> schedule.validateDuration(45))
                .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> schedule.validateDuration(15))
                .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> schedule.validateDuration(270))
                .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> schedule.validateDuration(null))
                .isInstanceOf(InvalidRequestException.class);
    }
}
