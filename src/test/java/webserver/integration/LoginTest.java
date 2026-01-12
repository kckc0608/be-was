package webserver.integration;

import db.UserDatabase;
import db.UserMemoryDatabase;
import model.User;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import webserver.core.ApplicationContext;
import webserver.fixture.HttpRequestFixture;
import webserver.fixture.UserFixture;
import webserver.integration.core.IntegrationTest;
import webserver.util.ResponseAssertionUtil;

import java.io.IOException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static exception.ErrorCode.LOGIN_FAILED_EMPTY_PASSWORD;
import static exception.ErrorCode.LOGIN_FAILED_EMPTY_USERNAME;
import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;

public class LoginTest extends IntegrationTest {

    @Test
    @DisplayName("POST /user/login 으로 요청을 보냈을 때 로그인에 성공하며, 메인화면으로 리다이렉트 한다")
    void postLoginSuccess() throws IOException, InterruptedException {
        // given
        User user = UserFixture.DEFAULT_USER;
        userDatabase.addUser(user);
        HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST(user.getUserId(), user.getPassword());

        // when
        HttpResponse<String> response = sendRequest(loginRequest);

        // then
        ResponseAssertionUtil.assertRedirect(response, "/index.html");
        ResponseAssertionUtil.assertHasCookie(response, COOKIE_SESSION_KEY);
    }

    @Test
    @DisplayName("POST /user/login 으로 로그인을 시도했을 때 사용자가 존재하지 않으면 404 응답을 전송한다")
    void postLoginFailedByUserNotFound() throws IOException, InterruptedException {
        // given
        HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST("no_user", "test");

        // when
        HttpResponse<String> response = sendRequest(loginRequest);

        // then
        Assertions.assertThat(response.statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("POST /user/login 으로 로그인을 시도했을 때 비밀번호가 틀렸다면 401 응답을 전송한다")
    void postLoginFailedByWrongPassword() throws IOException, InterruptedException {
        // given
        User user = UserFixture.DEFAULT_USER;
        userDatabase.addUser(user);
        HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST(user.getUserId(), "wrong_password");

        // when
        HttpResponse<String> response = sendRequest(loginRequest);

        // then
        Assertions.assertThat(response.statusCode()).isEqualTo(401);
    }

    @Test
    @DisplayName("POST /user/login 으로 로그인을 시도했을 때, 아이디와 비밀번호가 모두 비어있다면 400 응답을 전송한다")
    void postLoginFailedWhenUsernameIsNull() throws IOException, InterruptedException {
        // given
        HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST(null, null);

        // when
        HttpResponse<String> response = sendRequest(loginRequest);

        // then
        ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, LOGIN_FAILED_EMPTY_USERNAME);
    }

    @Nested
    class ValidateLoginRequestUsername {

        @Test
        @DisplayName("POST /user/login 으로 로그인을 시도했을 때, 아이디가 비어있다면 400 응답을 전송한다")
        void postLoginFailedWhenUsernameIsNull() throws IOException, InterruptedException {
            // given
            HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST(null, "test");

            // when
            HttpResponse<String> response = sendRequest(loginRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, LOGIN_FAILED_EMPTY_USERNAME);
        }

        @Test
        @DisplayName("POST /user/login 으로 로그인을 시도했을 때, 아이디가 빈 문자열이라면 400 응답을 전송한다")
        void postLoginFailedWhenUsernameIsEmpty() throws IOException, InterruptedException {
            // given
            HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST("", "test");

            // when
            HttpResponse<String> response = sendRequest(loginRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, LOGIN_FAILED_EMPTY_USERNAME);
        }

        @Test
        @DisplayName("POST /user/login 으로 로그인을 시도했을 때, 아이디가 공백 문자열이라면 400 응답을 전송한다")
        void postLoginFailedWhenUsernameIsBlank() throws IOException, InterruptedException {
            // given
            HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST(" ", "test");

            // when
            HttpResponse<String> response = sendRequest(loginRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, LOGIN_FAILED_EMPTY_USERNAME);
        }

    }

    @Nested
    class ValidateLoginRequestPassword {

        @Test
        @DisplayName("POST /user/login 으로 로그인을 시도했을 때, 비밀번호가 없다면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsNull() throws IOException, InterruptedException {
            // given
            HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST("test", null);

            // when
            HttpResponse<String> response = sendRequest(loginRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, LOGIN_FAILED_EMPTY_PASSWORD);
        }

        @Test
        @DisplayName("POST /user/login 으로 로그인을 시도했을 때, 비밀번호가 빈 문자열이라면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsEmpty() throws IOException, InterruptedException {
            // given
            HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST("test", "");

            // when
            HttpResponse<String> response = sendRequest(loginRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, LOGIN_FAILED_EMPTY_PASSWORD);
        }

        @Test
        @DisplayName("POST /user/login 으로 로그인을 시도했을 때, 비밀번호가 공백 문자열이라면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsBlank() throws IOException, InterruptedException {
            // given
            HttpRequest loginRequest = HttpRequestFixture.LOGIN_REQUEST("test", " ");

            // when
            HttpResponse<String> response = sendRequest(loginRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, LOGIN_FAILED_EMPTY_PASSWORD);
        }
    }
}
