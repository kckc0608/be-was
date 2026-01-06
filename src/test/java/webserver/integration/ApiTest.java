package webserver.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import webserver.util.FileUtil;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

public class ApiTest extends IntegrationTest {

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

    @Test
    @DisplayName("POST /user/create 로 회원가입에 성공한다")
    void postCreateUser() throws IOException, InterruptedException {
        // given
        String path = "/user/create";
        String formData = "username=test&password=test&email=test@a.com&nickname=test";
        HttpRequest request = HttpRequest.newBuilder(URI.create(TEST_HOST + path))
                .POST(HttpRequest.BodyPublishers.ofString(formData))
                .build();

        // when
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // then
        Optional<String> location = response.headers().firstValue("Location");
        Assertions.assertThat(response.statusCode()).isEqualTo(302);
        Assertions.assertThat(location).isPresent();
        Assertions.assertThat(location.get()).isEqualTo("/index.html");
    }

    @Test
    @DisplayName("GET /user/create 로 회원가입을 시도하면 405 에러가 발생한다")
    void getCreateUser405Error() throws IOException, InterruptedException {
        // given
        String path = "/user/create";
        String queryString = "username=test&password=test&email=test@a.com&nickname=test";
        HttpRequest request = HttpRequest.newBuilder(URI.create(TEST_HOST + path + "?" + queryString))
                .GET()
                .build();

        // when
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // then
        Assertions.assertThat(response.statusCode()).isEqualTo(405);
    }
}
