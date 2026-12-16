package hexlet.code.app.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BasePage {
	private String flash;
	private String flashType;
	private String activeNav;
}
