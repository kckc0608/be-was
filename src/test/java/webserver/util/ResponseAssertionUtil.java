package webserver.util;

import exception.ErrorCode;
import org.assertj.core.api.Assertions;
import util.FileUtil;
import webserver.model.http.response.Cookie;

import java.io.File;
import java.net.http.HttpResponse;
import java.util.Optional;

import static webserver.constant.WebServerConstant.STATIC_RESOURCE_PATH;

public class ResponseAssertionUtil {

    public static void assertRedirect(HttpResponse<String> response, String redirectPath) {
        Optional<String> location = response.headers().firstValue("Location");
        Assertions.assertThat(response.statusCode()).isEqualTo(302);
        Assertions.assertThat(location).isPresent();
        Assertions.assertThat(location.get()).isEqualTo(redirectPath);
    }

    public static void assertStaticResource(HttpResponse<String> response, String resourcePath) {
        File file = new File(STATIC_RESOURCE_PATH + resourcePath);
        String resourceData = new String(FileUtil.getFileContent(file));
        Assertions.assertThat(response.body()).isEqualTo(resourceData);
    }

    public static void assertHasCookie(HttpResponse<String> response, String cookieName) {
        Optional<String> cookieOpt = response.headers().firstValue("Set-Cookie");
        Assertions.assertThat(cookieOpt).isPresent();
        Cookie cookie = CookieParser.parseCookie(cookieOpt.get());
        Assertions.assertThat(cookie.name()).isEqualTo(cookieName);
    }

    public static void assertThrownByCustomExceptionWith(HttpResponse<String> response, ErrorCode errorCode) {
        Assertions.assertThat(response.statusCode()).isEqualTo(errorCode.getStatusCode().getStatusCode());
        Assertions.assertThat(response.body()).contains(errorCode.getMessage());
    }
}
