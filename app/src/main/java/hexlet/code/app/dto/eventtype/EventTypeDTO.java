package hexlet.code.app.dto.eventtype;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventTypeDTO {

    private Long id;
    private String title;
    private String description;
    private int durationMinutes;
    private Instant createdAt;
}
