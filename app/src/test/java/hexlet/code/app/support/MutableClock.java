package hexlet.code.app.support;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class MutableClock extends Clock {

    public static final Instant DEFAULT_INSTANT = Instant.parse("2026-12-16T10:00:00Z");

    private volatile Instant instant;
    private final ZoneId zone;

    public MutableClock(Instant instant, ZoneId zone) {
        this.instant = instant;
        this.zone = zone;
    }

    public void setInstant(Instant instant) {
        this.instant = instant;
    }

    public void reset() {
        this.instant = DEFAULT_INSTANT;
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new MutableClock(instant, zone);
    }

    @Override
    public Instant instant() {
        return instant;
    }

    public static MutableClock utcDefault() {
        return new MutableClock(DEFAULT_INSTANT, ZoneOffset.UTC);
    }
}
