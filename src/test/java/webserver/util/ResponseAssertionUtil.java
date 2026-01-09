package webserver.util;

import org.assertj.core.api.Assertions;
import webserver.model.http.Response;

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
}
