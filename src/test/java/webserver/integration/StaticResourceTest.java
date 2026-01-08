package webserver.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import webserver.integration.core.IntegrationTest;
import webserver.util.FileUtil;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

import static webserver.common.TestConstant.TEST_HOST;
import static webserver.constant.WebServerConstant.STATIC_RESOURCE_PATH;

public class StaticResourceTest extends IntegrationTest {

    @Test
    @DisplayName("/index.html 을 조회한다")
    void getMainIndex() throws IOException, InterruptedException {
        // given
        String path = "/index.html";
        HttpRequest request = HttpRequest.newBuilder(URI.create(TEST_HOST + path)).GET().build();

        // when
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // then
        File file = new File(STATIC_RESOURCE_PATH + path);
        String indexHtml = new String(FileUtil.getFileContent(file));
        Assertions.assertThat(response.statusCode()).isEqualTo(200);
        Assertions.assertThat(response.body()).isEqualTo(indexHtml);
    }
}
