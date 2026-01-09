package webserver.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import webserver.integration.core.IntegrationTest;
import webserver.util.ResponseAssertionUtil;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static webserver.common.TestConstant.TEST_HOST;

public class MyPageTest extends IntegrationTest {

    @Test
    @DisplayName("로그인 하지 않고 /mypage 를 조회하면 로그인 페이지로 리다이랙트 된다.")
    void getMainIndex() throws IOException, InterruptedException {
        // given
        String path = "/mypage";
        String returnPath = "/login";
        HttpRequest request = HttpRequest.newBuilder(URI.create(TEST_HOST + path)).GET().build();

        // when
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // then
        ResponseAssertionUtil.assertRedirect(response, returnPath);
    }
}
