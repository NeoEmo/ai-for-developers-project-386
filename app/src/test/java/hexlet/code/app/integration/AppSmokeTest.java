package hexlet.code.app.integration;

import hexlet.code.app.support.TestClockConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestClockConfig.class)
class AppSmokeTest {
	@LocalServerPort
	private int port;

	@Test
	void servesLandingPage() throws Exception {
		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request =
				HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/")).GET().build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

		Assertions.assertThat(response.statusCode()).isEqualTo(200);
		Assertions.assertThat(response.body()).contains("Calendar");
	}
}
