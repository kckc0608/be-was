package webserver.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import webserver.util.FileUtil;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiTest extends IntegrationTest {

    private static final String TEST_HOST = "http://localhost:9090";

    @Test
    @DisplayName("/index.html 을 조회한다")
    void getMainIndex() throws IOException, InterruptedException {
        // given
        String path = "/index.html";
        HttpRequest request = HttpRequest.newBuilder(URI.create(TEST_HOST + path)).GET().build();

        // when
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // then
        String indexHtml = FileUtil.getStaticFileContent(path);
        Assertions.assertThat(response.statusCode()).isEqualTo(200);
        Assertions.assertThat(response.body()).isEqualTo(indexHtml);
    }
}
