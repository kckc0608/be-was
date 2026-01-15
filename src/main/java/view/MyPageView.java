package view;

import model.User;

public class MyPageView extends LayoutView {

    public static String render(User user) {
        StringBuilder indexPage = new StringBuilder();
        indexPage.append(HTML_START);
        indexPage.append(renderHeader(user));
        indexPage.append(renderMyPage(user));
        indexPage.append(HTML_END);
        return indexPage.toString();
    }

    private static String renderMyPage(User user) {
        String nickname = user.getName();

        //language=HTML
        return """
        <div class="page">
            <h2 class="page-title">마이페이지</h2>

            <div class="profile_container">
              <div class="profile_box">
                  <div class="profile_image">
                    <img class="profile" src='""" + user.getProfileImage() + "' />" + """
                  </div>
                  <div class="profile_frame">
                      <div class="btn_profile">
                            <div class="btn_container">수정</div>
                      </div>
                      <div class="btn_bar"></div>
                      <div class="btn_profile">
                          <div class="btn_container">삭제</div>
                      </div>
                  </div>
            </div>

            <form class="form">
              <div class="textfield textfield_size_s input_margin">
                <p class="title_textfield">닉네임</p>
                <input
                  class="input_textfield"
                  value='""" + nickname + "'" + """
                  autocomplete="username"
                />
              </div>

              <div class="textfield textfield_size_s">
                <p class="title_textfield">비밀번호</p>
                <input
                  class="input_textfield"
                  type="password"
                  placeholder="비밀번호를 변경할 경우 입력해주세요"
                  autocomplete="current-password"
                />
              </div>

              <div class="textfield textfield_size_s">
                <p class="title_textfield">비밀번호 확인</p>
                <input
                  class="input_textfield"
                  type="password"
                  placeholder="한 번 더 입력해주세요"
                  autocomplete="current-password"
                />
              </div>

              <button
                id="registration-btn"
                class="btn btn_contained btn_size_m input_margin"
                type="button"
              >
                변경사항 저장
              </button>
            </form>
        </div>
    """;
    }
}
