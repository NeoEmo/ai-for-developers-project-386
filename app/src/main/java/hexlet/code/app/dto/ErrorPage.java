package hexlet.code.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ErrorPage extends BasePage {

    private final int status;
    private final String message;
    private final String backUrl;
    private final String backLabel;
}
