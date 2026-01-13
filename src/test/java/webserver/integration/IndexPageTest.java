package webserver.integration;

import model.Post;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import view.IndexView;
import webserver.integration.core.IntegrationTest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static webserver.common.TestConstant.TEST_HOST;

public class IndexPageTest extends IntegrationTest {

    @Test
    @DisplayName("/index.html 을 조회한다")
    void getMainIndex() throws IOException, InterruptedException {
        // given
        String path = "/index.html";
        HttpRequest request = HttpRequest.newBuilder(URI.create(TEST_HOST + path)).GET().build();

        // when
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // then
        Assertions.assertThat(response.statusCode()).isEqualTo(200);
        Assertions.assertThat(response.body()).isEqualTo(IndexView.render(false, null));
    }
}
