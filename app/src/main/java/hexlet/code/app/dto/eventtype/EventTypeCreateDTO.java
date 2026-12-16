package hexlet.code.app.dto.eventtype;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventTypeCreateDTO {

    @NotBlank(message = "Укажите название типа встречи")
    @Size(max = 200, message = "Название не должно превышать 200 символов")
    private String title;

    @Size(max = 2000, message = "Описание не должно превышать 2000 символов")
    private String description;

    @NotNull(message = "Укажите длительность встречи")
    @Min(value = 30, message = "Длительность должна быть не меньше 30 минут")
    @Max(value = 240, message = "Длительность должна быть не больше 240 минут")
    private Integer durationMinutes;
}
