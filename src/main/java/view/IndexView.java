package view;

import model.Comment;
import model.Post;

import java.util.List;

public class IndexView extends LayoutView {

    //language=HTML
    private static final String NO_POST = """
      <div class="wrapper">
        포스트가 존재하지 않습니다.
      </div>
                    """;

    private IndexView() {}

    public static String renderEmpty(boolean isLoggedIn) {
        StringBuilder indexPage = new StringBuilder();
        indexPage.append(HTML_START);
        indexPage.append(renderHeader(isLoggedIn));
        indexPage.append(NO_POST);
        indexPage.append(HTML_END);
        return indexPage.toString();
    }

    public static String render(boolean isLoggedIn, Post post, List<Comment> comments, Long postCount) {
        StringBuilder indexPage = new StringBuilder();
        indexPage.append(HTML_START);
        indexPage.append(renderHeader(isLoggedIn));
        indexPage.append(renderPost(post, comments.size()));
        indexPage.append(renderComments(comments));
        indexPage.append(renderBottomNav(post.getPostId(), postCount));
        indexPage.append(HTML_END);
        return indexPage.toString();
    }

    private static String renderPost(Post post, int commentsCount) {
        StringBuilder postArea = new StringBuilder();
        //language=HTML
        String postAreaStart = """
      <div class="wrapper">
        <div class="post">
          <a href="/mypage">
            <div class="post__account">
              <img class="post__account__img" />
              <p class="post__account__nickname">account</p>
            </div>
          </a>
          <img class="post__img" src='""" + post.getImageUrl() + "' />" + """
          <div class="post__menu">
            <ul class="post__menu__personal">
              <li>
                <button class="post__menu__btn">
                  <img src="./img/like.svg" />
                </button>
              </li>
              <li>
                <div class="like-count">
                  """
                + post.getLikeCount() +
                  """
                </div>
              </li>
              <li>
                <button class="post__menu__btn">
                  <img src="./img/comment.svg" />
                </button>
              </li>
              <li>
                <div class="like-count">
                  """
                + commentsCount +
                  """
                </div>
              </li>
            </ul>
            <button class="post__menu__btn">
              <img src="./img/bookMark.svg" />
            </button>
          </div>
          <p class="post__article">
          """;

        String content = post.getContent();
//            우리는 시스템 아키텍처에 대한 일관성 있는 접근이 필요하며, 필요한
//            모든 측면은 이미 개별적으로 인식되고 있다고 생각합니다. 즉, 응답이
//            잘 되고, 탄력적이며 유연하고 메시지 기반으로 동작하는 시스템 입니다.
//            우리는 이것을 리액티브 시스템(Reactive Systems)라고 부릅니다.
//            리액티브 시스템으로 구축된 시스템은 보다 유연하고, 느슨한 결합을
//            갖고, 확장성 이 있습니다. 이로 인해 개발이 더 쉬워지고 변경 사항을
//            적용하기 쉬워집니다. 이 시스템은 장애 에 대해 더 강한 내성을 지니며,
//            비록 장애가 발생 하더라도, 재난이 일어나기 보다는 간결한 방식으로
//            해결합니다. 리액티브 시스템은 높은 응답성을 가지며 사용자 에게
//            효과적인 상호적 피드백을 제공합니다.

        //language=HTML
        String postAreaEnd = """
          </p>
        </div>""";

        postArea.append(postAreaStart);
        postArea.append(content);
        postArea.append(postAreaEnd);
        return postArea.toString();
    }

    private static String renderComments(List<Comment> comments) {
        //language=HTML
        StringBuilder commentArea = new StringBuilder("""
        <ul class="comment">
        """);
        for (int i = 0; i < comments.size(); i++) {
            String commentHtml = convertCommentToHtml(comments.get(i), i > 2);
            commentArea.append(commentHtml);
        }
        //language=HTML
        String commentAreaEnd = """
          <button id="show-all-btn" class="btn btn_ghost btn_size_m">
            모든 댓글 보기(""" + comments.size() + "개)" + """
          </button>
        </ul>""";
        if (comments.size() > 3) {
            commentArea.append(commentAreaEnd);
        }
        return commentArea.toString();
    }

    private static String convertCommentToHtml(Comment comment, boolean isHidden) {
        //language=HTML
        return """
          <li class="comment__item """
               + (isHidden ? " hidden" : "") + """
          ">
            <div class="comment__item__user">
              <img class="comment__item__user__img" />
              <p class="comment__item__user__nickname">account</p>
            </div>
            <p class="comment__item__article">
            """ + comment.getContent() + """
            </p>
          </li>
        """;
    }

    private static String renderBottomNav(Long postId, Long postCount) {
        long prevId = postId - 1;
        long nextId = postId + 1;

        boolean hasPrev = prevId > 0;
        boolean hasNext = nextId <= postCount;

        // 이전/다음은 활성일 때만 <a>, 비활성일 땐 <span>
        String prevButtonHtml = hasPrev
                ? """
          <a class="nav__menu__item__btn" href='/post?postId=""" + prevId + """
          '>
            <img class="nav__menu__item__img" src="./img/ci_chevron-left.svg" />
            이전 글
          </a>
          """
                : """
          <span class="nav__menu__item__btn nav__menu__item__btn--disabled">
            <img class="nav__menu__item__img" src="./img/ci_chevron-left.svg" />
            이전 글
          </span>
          """;

        String nextButtonHtml = hasNext
                ? """
          <a class="nav__menu__item__btn" href='/post?postId=""" + nextId + """
          '>
            다음 글
            <img class="nav__menu__item__img" src="./img/ci_chevron-right.svg" />
          </a>
          """
                : """
          <span class="nav__menu__item__btn nav__menu__item__btn--disabled">
            다음 글
            <img class="nav__menu__item__img" src="./img/ci_chevron-right.svg" />
          </span>
          """;

        //language=HTML
        return """
    <nav class="nav">
      <ul class="nav__menu">
        <li class="nav__menu__item">
    """ + prevButtonHtml + """
        </li>
        <li class="nav__menu__item">
          <a class="btn btn_ghost btn_size_m" href='/comment?postId=""" + postId + """
          '>댓글 작성</a>
        </li>
        <li class="nav__menu__item">
    """ + nextButtonHtml + """
        </li>
      </ul>
    </nav>
    """;
    }
}
