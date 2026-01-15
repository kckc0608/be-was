package webserver.core.mapper;

import webserver.core.convertor.MultipartFormMessageConvertor;
import webserver.model.http.HttpHeader;
import webserver.model.http.request.MultipartForm;
import webserver.model.http.request.RequestHeader;
import webserver.util.HttpRequestParser;

import java.lang.reflect.Type;

// TODO : 실제 컨버팅 로직을 수행하는 convertor 를 따로 두고, 이 클래스는 convertor mapper 역할로 수정
public class HttpMessageConvertor<T> {

    public T convert(RequestHeader header, byte[] rawBody, Type bodyType) {
        if (bodyType.equals(String.class)) {
            return (T) new String(rawBody);
        }
        if (bodyType.equals(byte[].class)) {
            return (T) rawBody;
        }
        if (bodyType.equals(Void.class)) {
            return null;
        }
        if (bodyType.equals(MultipartForm.class)) {
            // TODO : MultipartForm 파싱 로직 별도 컨버터로 분리
            String contentType = header.headers().get("content-type");
            if (contentType == null) {
                throw new RuntimeException("[HttpMessageConvertor] MultipartForm Type should have content-type header");
            }

            HttpHeader contentTypeHeader = HttpRequestParser.parseHeaderValue("content-type", contentType);
            if (!contentTypeHeader.value().equals("multipart/form-data")) {
                throw new RuntimeException("[HttpMessageConvertor] MultipartForm Type's content-type header must be multipart/form-data");
            }

            String boundary = contentTypeHeader.params().get("boundary");
            if (boundary == null) {
                throw new RuntimeException("[HttpMessageConvertor] MultipartForm Type should have content-type header's boundary parameter");
            }

            MultipartFormMessageConvertor convertor = new MultipartFormMessageConvertor(boundary);
            return (T) convertor.convert(rawBody);
        }
        throw new RuntimeException("[HttpMessageConvertor] unsupported body type: " + bodyType);
    }
}
