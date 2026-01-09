package webserver.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import webserver.fixture.HttpRequestFixture;
import webserver.integration.core.IntegrationTest;
import webserver.model.http.Cookie;
import webserver.util.CookieParser;

import java.io.IOException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static webserver.constant.WebServerConstant.COOKIE_SESSION_KEY;

public class LogoutTest extends IntegrationTest {

    @Test
    @DisplayName("POST /user/logout 으로 로그아웃을 시도했을 때 쿠키에서 세션키를 삭제한다.")
    void postLoginFailedByWrongPassword() throws IOException, InterruptedException {
        // given
        HttpRequest logoutRequest = HttpRequestFixture.LOGOUT_REQUEST("sessionKey");

        // when
        HttpResponse<String> response = httpClient.send(logoutRequest, HttpResponse.BodyHandlers.ofString());

        // then
        Assertions.assertThat(response.statusCode()).isEqualTo(302);
        Assertions.assertThat(response.headers().firstValue("Location")).isPresent();
        Assertions.assertThat(response.headers().firstValue("Location").get()).isEqualTo("/index.html");
        Assertions.assertThat(response.headers().allValues("Set-Cookie")).hasSize(1);
        Assertions.assertThat(response.headers().firstValue("Set-Cookie")).isPresent();
        String rawCookie = response.headers().firstValue("Set-Cookie").get();
        Cookie cookie = CookieParser.parseCookie(rawCookie);
        Assertions.assertThat(cookie)
                .hasFieldOrPropertyWithValue("name", COOKIE_SESSION_KEY)
                .hasFieldOrPropertyWithValue("maxAge", 0L)
                .hasFieldOrPropertyWithValue("path", "/");
    }
}
