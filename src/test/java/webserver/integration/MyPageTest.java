package webserver.integration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import webserver.fixture.HttpRequestFixture;
import webserver.integration.core.IntegrationTest;
import webserver.util.ResponseAssertionUtil;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static java.net.http.HttpRequest.*;
import static webserver.common.TestConstant.TEST_HOST;
import static webserver.model.http.HttpMethod.*;

public class MyPageTest extends IntegrationTest {

    private static final String TEST_PATH = "/mypage";

    @Test
    @DisplayName("로그인 하지 않고 /mypage 를 조회하면 로그인 페이지로 리다이랙트 된다.")
    void failedToGetMyPageWhenNotLoggedIn() throws IOException, InterruptedException {
        // given
        String returnPath = "/login";
        HttpRequest request = newBuilder(URI.create(TEST_HOST + TEST_PATH)).GET().build();

        // when
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // then
        ResponseAssertionUtil.assertRedirect(response, returnPath);
    }

    @Test
    @DisplayName("로그인 후 /mypage 를 조회하면 마이페이지 화면이 조회된다.")
    void getMyPage() throws IOException, InterruptedException {
        // given
        HttpRequest request = HttpRequestFixture.AUTHENTICATED_REQUEST(sessionKey, GET, TEST_PATH, BodyPublishers.noBody());

        // when
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // then
        Assertions.assertThat(response.statusCode()).isEqualTo(200);
        ResponseAssertionUtil.assertStaticResource(response, TEST_PATH + "/index.html");
    }
}
