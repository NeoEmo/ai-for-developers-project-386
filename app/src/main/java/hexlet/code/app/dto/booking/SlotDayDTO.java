package hexlet.code.app.dto.booking;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SlotDayDTO {

    private final LocalDate date;
    private final List<SlotDTO> slots;
}
