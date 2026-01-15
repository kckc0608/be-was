package view;

import model.User;

public class LayoutView {

    //language=HTML
    protected static final String HTML_START = """
<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <link href="./reset.css" rel="stylesheet" />
    <link href="./global.css" rel="stylesheet" />
    <link href="./main.css" rel="stylesheet" />
    <script src="/main.js" defer></script>
  </head>
  <body>
    <div class="container">
""";

    //language=HTML
    protected static final String HTML_END = """
      </div>
    </div>
  </body>
</html>
""";

    protected static String renderHeader(User user) {
        if (user != null) {
            String userName = user.getUserId();

            //language=HTML
            return """
      <header class="header">
        <a href="/main"><img src="../img/signiture.svg" /></a>
        <ul class="header__menu">
          <li class="header__menu__item header__menu__item--user">
            안녕하세요, 
            <a href="/mypage" class="header__user-link">
              <strong>""" + userName + "</strong>" + """
            </a>님!
          </li>
          <li class="header__menu__item">
            <a class="btn btn_contained btn_size_s" href="/article">글쓰기</a>
          </li>
          <li class="header__menu__item">
            <button id="logout-btn" class="btn btn_ghost btn_size_s">
              로그아웃
            </button>
          </li>
        </ul>
      </header>""";
        }
        //language=HTML
        return """
      <header class="header">
        <a href="/"><img src="./img/signiture.svg" /></a>
        <ul class="header__menu">
          <li class="header__menu__item">
            <a class="btn btn_contained btn_size_s" href="/login">로그인</a>
          </li>
          <li class="header__menu__item">
            <a class="btn btn_ghost btn_size_s" href="/registration">
              회원 가입
            </a>
          </li>
        </ul>
      </header>""";
    }
}
