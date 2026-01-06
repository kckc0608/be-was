package webserver.unit.util;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import webserver.util.UrlParser;

import java.util.Map;

public class UrlParserTest {

    @Nested
    class GetPathTest {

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

    @Nested
    class GetParamsTest {

        @Test
        void key_value_쌍이_없는_url이_들어오면_빈_Map_객체를_응답한다() {
            // given
            String uri = "/user/create";

            // when
            Map<String, String> params = UrlParser.getParams(uri);

            // then
            Assertions.assertThat(params.size()).isZero();
        }

        @Test
        void key_value_쌍이_1개인_url의_파싱에_성공한다() {
            // given
            String uri = "/user/create?username=test";

            // when
            Map<String, String> params = UrlParser.getParams(uri);

            // then
            Assertions.assertThat(params).hasSize(1);
            Assertions.assertThat(params.get("username")).isEqualTo("test");
        }

        @Test
        void key_value_쌍이_2개인_url의_파싱에_성공한다() {
            // given
            String uri = "/user/create?username=test&password=test22";

            // when
            Map<String, String> params = UrlParser.getParams(uri);

            // then
            Assertions.assertThat(params).hasSize(2);
            Assertions.assertThat(params.get("username")).isEqualTo("test");
            Assertions.assertThat(params.get("password")).isEqualTo("test22");
        }

        // TODO : 쿼리 스트링 파싱 실패 테스트 작성
    }
}
