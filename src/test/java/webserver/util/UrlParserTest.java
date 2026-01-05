package webserver.util;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class UrlParserTest {

    @Nested
    public class GetPathTest {

        @Test
        void 기본적인_url에서_path만_가져오는데_성공한다() {
            // given
            String uri = "/index.html";
            String expectedPath = "/index.html";

            // when
            String path = UrlParser.getPath(uri);

            // then
            Assertions.assertThat(path).isEqualTo(expectedPath);
        }

        @Test
        void 쿼리스트링이_포함된_url에서_path만_가져오는데_성공한다() {
            // given
            String uri = "/user/create?username=test&password=test";
            String expectedPath = "/user/create";

            // when
            String path = UrlParser.getPath(uri);

            // then
            Assertions.assertThat(path).isEqualTo(expectedPath);
        }
    }
}
