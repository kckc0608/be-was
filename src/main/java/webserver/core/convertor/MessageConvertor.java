package webserver.core.convertor;

public interface MessageConvertor<T> {
    T convert( byte[] body);
}
