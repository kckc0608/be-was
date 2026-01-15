package webserver.core.convertor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import webserver.model.http.HttpHeader;
import webserver.model.http.request.MultipartForm;
import webserver.util.HttpRequestParser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * multipart parsing RFC 7578 - <a href="https://datatracker.ietf.org/doc/html/rfc7578">link</a>
 */
public class MultipartFormMessageConvertor implements MessageConvertor<MultipartForm> {

    private static final Logger logger = LoggerFactory.getLogger(MultipartFormMessageConvertor.class);
    private static final byte[] headerBodySplitter = "\r\n\r\n".getBytes();

    private final byte[] boundary;

    public MultipartFormMessageConvertor(String boundary) {
        this.boundary = ("--" + boundary).getBytes();
    }

    @Override
    public MultipartForm convert(byte[] body) {
        Map<String, MultipartForm.Part> parts = parseRawParts(body).stream()
                .map(this::parsePart)
                .collect(Collectors.toMap(MultipartForm.Part::name, part -> part));

        return new MultipartForm(parts);
    }

    private List<byte[]> parseRawParts(byte[] body) {
        List<byte[]> rawParts = new ArrayList<>();
        int startIndex = 0;
        for (int i = boundary.length+1; i < body.length; i++) {
            if (isBoundaryBytes(body, i)) {
                int endIdx = i-2-boundary.length;
                if (endIdx > 0) {
                    byte[] rawPart = Arrays.copyOfRange(body, startIndex, endIdx);
                    rawParts.add(rawPart);
                }
                startIndex = i+1;
            }
        }

        return rawParts;
    }

    /**
     * boundary 문자열은 boundary 문자열 + '\r\n' 이거나 boundary 문자열 + '--' 이다.
     * @param body
     * @param index
     * @return
     */
    private boolean isBoundaryBytes(byte[] body, int index) {
        int startIdx = index-2-boundary.length+1;
        for (int i = startIdx; i <= index-2; i++) {
            if (boundary[i-startIdx] != body[i]) {
                return false;
            }
        }

        if (body[index-1] == '\r' && body[index] == '\n') {
            return true;
        }

        if (body[index-1] == '-' && body[index] == '-') {
            return true;
        }

        return false;
    }

    private MultipartForm.Part parsePart(byte[] rawPart) {
        for (int i = headerBodySplitter.length-1; i < rawPart.length; i++) {
            if (isHeaderBodySplitter(rawPart, i)) {
                int endIdx = i-headerBodySplitter.length+1;
                if (endIdx > 0) {
                    byte[] partHeader = Arrays.copyOfRange(rawPart, 0, endIdx);
                    byte[] partBody = Arrays.copyOfRange(rawPart, i+1, rawPart.length-1);
                    logger.debug("[MultipartFormMessageConvertor] part header: {}", new String(partHeader));
                    Map<String, HttpHeader> headers = HttpRequestParser.parseHeaders(new String(partHeader));
                    return MultipartForm.Part.of(headers, partBody);
                }
            }
        }

        throw new RuntimeException("[MultipartFormMessageConvertor] failed to parse part");
    }

    private boolean isHeaderBodySplitter(byte[] rawPart, int index) {
        int startIdx = index-headerBodySplitter.length+1;
        for (int i = startIdx; i <= index; i++) {
            if (headerBodySplitter[i-startIdx] != rawPart[i]) {
                return false;
            }
        }
        return true;
    }
}
