package webserver.util;

import java.util.HashMap;
import java.util.Map;

public class UrlParser {

    public static String getPath(String url) {
        int queryStartIndex = url.indexOf('?');
        if (queryStartIndex == -1) {
            return url;
        }
        return url.substring(0, queryStartIndex);
    }

    public static Map<String, String> getParams(String url) {
        Map<String, String> params = new HashMap<>();
        String queryString = url.substring(url.indexOf('?'));
        String[] queryPairs = queryString.split("&");
        for (String pair : queryPairs) {
            String[] keyValue = pair.split("=");
            params.put(keyValue[0], keyValue[1]);
        }

        return params;
    }
}

