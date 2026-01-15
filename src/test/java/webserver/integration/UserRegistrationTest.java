package webserver.integration;

import model.User;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import webserver.fixture.HttpRequestFixture;
import webserver.integration.core.IntegrationTest;
import webserver.util.ResponseAssertionUtil;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static exception.ErrorCode.USER_REGISTRATION_FAILED_EMPTY_NICKNAME;
import static exception.ErrorCode.USER_REGISTRATION_FAILED_EMPTY_PASSWORD;
import static exception.ErrorCode.USER_REGISTRATION_FAILED_EMPTY_USERNAME;
import static exception.ErrorCode.USER_REGISTRATION_FAILED_NICKNAME_DUPLICATED;
import static exception.ErrorCode.USER_REGISTRATION_FAILED_SHORT_NICKNAME;
import static exception.ErrorCode.USER_REGISTRATION_FAILED_SHORT_PASSWORD;
import static exception.ErrorCode.USER_REGISTRATION_FAILED_SHORT_USERNAME;
import static exception.ErrorCode.USER_REGISTRATION_FAILED_USERNAME_DUPLICATED;
import static webserver.common.TestConstant.TEST_HOST;

public class UserRegistrationTest extends IntegrationTest {

    @Test
    @DisplayName("POST /user/create 로 회원가입에 성공하면 로그인 화면으로 리다이렉트 된다.")
    void postCreateUser() throws IOException, InterruptedException {
        // given
        HttpRequest request = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                "user1", "test", "user1");

        // when
        HttpResponse<String> response = sendRequest(request);

        // then
        ResponseAssertionUtil.assertRedirect(response, "/login");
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
    @DisplayName("POST /user/create 로 회원가입을 할 때 모든 필드가 비어있다면 400 에러가 발생한다")
    void userRegistrationFailedWholeFieldEmpty() throws IOException, InterruptedException {
        // given
        HttpRequest request = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                null, null, null);

        // when
        HttpResponse<String> response = sendRequest(request);

        // then
        ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_EMPTY_USERNAME);
    }

    @Test
    @DisplayName("POST /user/create 로 회원가입을 할 때 이미 존재하는 아이디라면 400 에러가 발생한다")
    void userRegistrationFailedDuplicatedUsername() throws IOException, InterruptedException {
        // given
        userDatabase.addUser(new User("user1", "test", "test", null));
        HttpRequest request = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                "user1", "1234", "user1");

        // when
        HttpResponse<String> response = sendRequest(request);

        // then
        ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_USERNAME_DUPLICATED);
    }

    @Test
    @DisplayName("POST /user/create 로 회원가입을 할 때 이미 존재하는 닉네임이라면 400 에러가 발생한다")
    void userRegistrationFailedDuplicatedNickname() throws IOException, InterruptedException {
        // given
        userDatabase.addUser(new User("user1", "test", "test", null));
        HttpRequest request = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                "user2", "1234", "test");

        // when
        HttpResponse<String> response = sendRequest(request);

        // then
        ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_NICKNAME_DUPLICATED);
    }

    @Nested
    class ValidateUserRegistrationRequestUsername {

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 아이디가 비어있다면 400 응답을 전송한다")
        void postLoginFailedWhenUsernameIsNull() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    null, "test", "test");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_EMPTY_USERNAME);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 아이디가 빈 문자열이라면 400 응답을 전송한다")
        void postLoginFailedWhenUsernameIsEmpty() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "", "test", "test");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_EMPTY_USERNAME);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 아이디가 공백 문자열이라면 400 응답을 전송한다")
        void postLoginFailedWhenUsernameIsBlank() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    " ", "test", "test");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_EMPTY_USERNAME);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 아이디가 영문 4글자 미만이라면 400 응답을 전송한다")
        void postLoginFailedWhenUsernameIsShortEnglish() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "abc", "test", "test");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_SHORT_USERNAME);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 아이디가 한글 4글자 미만이라면 400 응답을 전송한다")
        void postLoginFailedWhenUsernameIsShortKorean() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "가나다", "test", "test");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_SHORT_USERNAME);
        }
    }

    @Nested
    class ValidateUserRegistrationRequestPassword {

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 비밀번호가 없다면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsNull() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "test", null, "test");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_EMPTY_PASSWORD);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 비밀번호가 빈 문자열이라면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsEmpty() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "test", "", "test");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_EMPTY_PASSWORD);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 비밀번호가 공백 문자열이라면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsBlank() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "test", " ", "test");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_EMPTY_PASSWORD);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 비밀번호가 영문 4글자 미만이라면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsShortEnglish() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "test", "abc", "test");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_SHORT_PASSWORD);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 비밀번호가 한글 4글자 미만이라면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsShortKorean() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "test", "가나다", "test");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_SHORT_PASSWORD);
        }
    }

    @Nested
    class ValidateUserRegistrationRequestNickname {

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 닉네임이 없다면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsNull() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "test", "test", null);

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_EMPTY_NICKNAME);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 닉네임이 빈 문자열이라면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsEmpty() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "test", "test", "");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_EMPTY_NICKNAME);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 닉네임이 공백 문자열이라면 400 응답을 전송한다")
        void postLoginFailedWhenPasswordIsBlank() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "test", "test", " ");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_EMPTY_NICKNAME);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 닉네임이 영문 4글자 미만이라면 400 응답을 전송한다")
        void postLoginFailedWhenNicknameIsShortEnglish() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "test", "1234", "abc");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_SHORT_NICKNAME);
        }

        @Test
        @DisplayName("POST /user/create 으로 회원가입을 시도했을 때, 닉네임이 한글 4글자 미만이라면 400 응답을 전송한다")
        void postLoginFailedWhenNicknameIsShortKorean() throws IOException, InterruptedException {
            // given
            HttpRequest userRegistrationRequest = HttpRequestFixture.USER_REGISTRATION_REQUEST(
                    "test", "1234", "가나다");

            // when
            HttpResponse<String> response = sendRequest(userRegistrationRequest);

            // then
            ResponseAssertionUtil.assertThrownByCustomExceptionWith(response, USER_REGISTRATION_FAILED_SHORT_NICKNAME);
        }
    }
}
