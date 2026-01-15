package view.error;

import model.User;
import view.LayoutView;

public class NotFoundView extends LayoutView {

    //language=HTML
    private static final String NOT_FOUND_RESOURCE_HTML = """
      <div class="wrapper">
        4😭4: 요청하신 페이지를 찾을 수 없습니다
      </div>
                    """;

    public static String render(User user) {
        StringBuilder page = new StringBuilder();
        page.append(HTML_START);
        page.append(renderHeader(user));
        page.append(NOT_FOUND_RESOURCE_HTML);
        page.append(HTML_END);
        return page.toString();
    }
}
