package hexlet.code.app.mapper;

import hexlet.code.app.dto.eventtype.EventTypeDTO;
import hexlet.code.app.model.EventType;

public final class EventTypeMapper {

    private EventTypeMapper() {
    }

    public static EventTypeDTO toDto(EventType eventType) {
        return new EventTypeDTO(
                eventType.getId(),
                eventType.getTitle(),
                eventType.getDescription(),
                eventType.getDurationMinutes(),
                eventType.getCreatedAt()
        );
    }
}
