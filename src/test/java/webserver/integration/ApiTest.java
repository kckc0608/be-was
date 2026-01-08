package webserver.integration;

import db.Database;
import model.User;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import webserver.fixture.HttpRequestFixture;
import webserver.fixture.UserFixture;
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
        File file = new File(STATIC_RESOURCE_PATH + path);
        String indexHtml = new String(FileUtil.getFileContent(file));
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

    @Test
    @DisplayName("POST /user/login 으로 로그인을 시도했을 때 로그인에 성공한다")
    void postLoginSuccess() throws IOException, InterruptedException {
        // given
        User user = UserFixture.DEFAULT_USER;
        Database.addUser(user);
        HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST(user.getUserId(), user.getPassword());

        // when
        HttpResponse<String> response = httpClient.send(loginRequest, HttpResponse.BodyHandlers.ofString());

        // then
        Optional<String> location = response.headers().firstValue("Location");
        Assertions.assertThat(response.statusCode()).isEqualTo(302);
        Assertions.assertThat(location).isPresent();
        Assertions.assertThat(location.get()).isEqualTo("/index.html");
    }

    @Test
    @DisplayName("POST /user/login 으로 로그인을 시도했을 때 사용자가 존재하지 않으면 404 응답을 전송한다")
    void postLoginFailedByUserNotFound() throws IOException, InterruptedException {
        // given
        HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST("test", "test");

        // when
        HttpResponse<String> response = httpClient.send(loginRequest, HttpResponse.BodyHandlers.ofString());

        // then
        Assertions.assertThat(response.statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("POST /user/login 으로 로그인을 시도했을 때 비밀번호가 틀렸다면 401 응답을 전송한다")
    void postLoginFailedByWrongPassword() throws IOException, InterruptedException {
        // given
        User user = UserFixture.DEFAULT_USER;
        Database.addUser(user);
        HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST(user.getUserId(), "wrong_password");

        // when
        HttpResponse<String> response = httpClient.send(loginRequest, HttpResponse.BodyHandlers.ofString());

        // then
        Assertions.assertThat(response.statusCode()).isEqualTo(401);
    }
}
