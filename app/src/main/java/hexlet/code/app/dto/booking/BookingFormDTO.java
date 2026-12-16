package hexlet.code.app.dto.booking;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingFormDTO {

    private String start;

    @NotBlank(message = "Укажите имя")
    @Size(max = 200, message = "Имя не должно превышать 200 символов")
    private String guestName;

    @NotBlank(message = "Укажите email")
    @Email(message = "Укажите корректный email")
    @Size(max = 254, message = "Email не должен превышать 254 символа")
    private String guestEmail;
}
