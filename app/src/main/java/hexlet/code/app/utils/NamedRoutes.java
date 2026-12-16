package hexlet.code.app.utils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public final class NamedRoutes {

    public static final String HOME = "/";
    public static final String OWNER = "/owner";
    public static final String OWNER_EVENT_TYPES = "/owner/event-types";

    private NamedRoutes() {
    }

    public static String eventTypePath(Long id) {
        return "/event-types/" + id;
    }

    public static String bookPostPath(Long eventTypeId) {
        return eventTypePath(eventTypeId) + "/book";
    }

    public static String bookPath(Long eventTypeId, Instant start) {
        return bookPostPath(eventTypeId) + "?start="
                + URLEncoder.encode(start.toString(), StandardCharsets.UTF_8);
    }
}
