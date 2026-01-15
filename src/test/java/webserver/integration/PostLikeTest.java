package webserver.integration;

import db.PostDatabase;
import model.Post;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import webserver.core.ApplicationContext;
import webserver.fixture.HttpRequestFixture;
import webserver.integration.core.IntegrationTest;

import java.io.IOException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class PostLikeTest extends IntegrationTest {

    private PostDatabase postDatabase;

    @BeforeEach
    public void setup() {
        postDatabase = ApplicationContext.getObjectFromContainer(PostDatabase.class);
        postDatabase.save(new Post("post", "imageUrl"));
    }

    @Test
    @DisplayName("로그인 하지 않고 게시글에 좋아요를 누른다.")
    void likePostWithoutLogin() throws IOException, InterruptedException {
        // given
        List<Post> posts = postDatabase.findAll();
        Long postId = posts.get(0).getPostId();
        HttpRequest request = HttpRequestFixture.UNAUTHENTICATED_POST_LIKE_REQUEST(postId);

        // when
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // then
        Assertions.assertThat(response.statusCode()).isEqualTo(200);
        Assertions.assertThat(postDatabase.findById(postId).orElseThrow().getLikeCount()).isEqualTo(1);
    }

}
