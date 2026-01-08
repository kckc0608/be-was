package webserver.integration;

import db.Database;
import model.User;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import webserver.fixture.HttpRequestFixture;
import webserver.fixture.UserFixture;
import webserver.integration.core.IntegrationTest;

import java.io.IOException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

public class LoginTest extends IntegrationTest {

    @Test
    @DisplayName("POST /user/login 으로 요청을 보냈을 때 로그인에 성공한다")
    void postLoginSuccess() throws IOException, InterruptedException {
        // given
        User user = UserFixture.DEFAULT_USER;
        Database.addUser(user);
        HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST(user.getUserId(), user.getPassword());

        // when
        HttpResponse<String> response = httpClient.send(loginRequest, HttpResponse.BodyHandlers.ofString());

        // then
        Optional<String> location = response.headers().firstValue("Location");
        Optional<String> cookie = response.headers().firstValue("Set-Cookie");
        Assertions.assertThat(response.statusCode()).isEqualTo(302);
        Assertions.assertThat(location).isPresent();
        Assertions.assertThat(location.get()).isEqualTo("/index.html");
        Assertions.assertThat(cookie).isPresent();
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
