package webserver.util;

import java.util.HashMap;
import java.util.Map;

public class UrlParser {

    private static final String QUERY_STRING_SPLITTER = "?";

    public static String getPath(String url) {
        int queryStartIndex = url.indexOf('?');
        if (queryStartIndex == -1) {
            return url;
        }
        return url.substring(0, queryStartIndex);
    }

    public static Map<String, String> getParams(String url) {
        Map<String, String> params = new HashMap<>();

        String queryString = getQueryString(url);
        if (!queryString.isEmpty()) {
            String[] queryPairs = queryString.split("&");
            for (String pair : queryPairs) {
                String[] keyValue = pair.split("=");
                if (keyValue.length != 2) {
                    throw new IllegalArgumentException("Invalid query string key-value pair: " + pair);
                }
                params.put(keyValue[0], keyValue[1]);
            }
        }

        return params;
    }

    private static String getQueryString(String url) {
        int queryStartIndex = url.indexOf(QUERY_STRING_SPLITTER);

        if (queryStartIndex == -1) {
            return "";
        }
        return url.substring(queryStartIndex + 1);
    }
}

