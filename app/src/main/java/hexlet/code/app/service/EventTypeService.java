package hexlet.code.app.service;

import hexlet.code.app.dto.eventtype.EventTypeCreateDTO;
import hexlet.code.app.dto.eventtype.EventTypeDTO;
import hexlet.code.app.exception.InvalidRequestException;
import hexlet.code.app.exception.ResourceNotFoundException;
import hexlet.code.app.mapper.EventTypeMapper;
import hexlet.code.app.model.EventType;
import hexlet.code.app.repository.EventTypeRepository;
import java.time.Clock;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventTypeService {

    private final EventTypeRepository eventTypeRepository;
    private final ScheduleService scheduleService;
    private final Clock clock;

    @Transactional
    public EventTypeDTO create(EventTypeCreateDTO dto) {
        if (dto == null) {
            throw new InvalidRequestException("Тело запроса обязательно");
        }
        String title = dto.getTitle() == null ? "" : dto.getTitle().trim();
        if (title.isEmpty() || title.length() > 200) {
            throw new InvalidRequestException("Название должно содержать от 1 до 200 символов");
        }
        String description = dto.getDescription() == null ? "" : dto.getDescription();
        if (description.length() > 2000) {
            throw new InvalidRequestException("Описание не должно превышать 2000 символов");
        }
        scheduleService.validateDuration(dto.getDurationMinutes());
        EventType eventType = new EventType(title, description, dto.getDurationMinutes(), clock.instant());
        return EventTypeMapper.toDto(eventTypeRepository.save(eventType));
    }

    @Transactional(readOnly = true)
    public List<EventTypeDTO> list() {
        return eventTypeRepository.findAllByOrderByIdAsc().stream()
                .map(EventTypeMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventTypeDTO get(Long id) {
        return EventTypeMapper.toDto(getEntity(id));
    }

    @Transactional(readOnly = true)
    public EventType getEntity(Long id) {
        return eventTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Тип встречи не найден: " + id));
    }
}
