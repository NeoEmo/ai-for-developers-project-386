package hexlet.code.app.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ErrorResponse {

    private final String message;
    private final List<String> details;

    public ErrorResponse(String message) {
        this(message, null);
    }
}
