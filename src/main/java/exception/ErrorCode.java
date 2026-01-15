package exception;

import webserver.model.http.StatusCode;

import static webserver.model.http.StatusCode.BAD_REQUEST;
import static webserver.model.http.StatusCode.NOT_AUTHORIZED;
import static webserver.model.http.StatusCode.NOT_FOUND;

public enum ErrorCode {

    STATIC_RESOURCE_NOT_FOUND(NOT_FOUND, "정적 리소스 파일이 존재하지 않습니다"),
    USER_NOT_EXISTS(NOT_FOUND, "사용자가 존재하지 않습니다."),

    USER_REGISTRATION_FAILED_EMPTY_USERNAME(BAD_REQUEST, "아이디는 필수 항목입니다."),
    USER_REGISTRATION_FAILED_EMPTY_PASSWORD(BAD_REQUEST, "비밀번호는 필수 항목입니다."),
    USER_REGISTRATION_FAILED_EMPTY_NICKNAME(BAD_REQUEST, "닉네임은 필수 항목입니다."),
    USER_REGISTRATION_FAILED_SHORT_USERNAME(BAD_REQUEST, "아이디는 최소 4글자 이상이어야 합니다."),
    USER_REGISTRATION_FAILED_SHORT_PASSWORD(BAD_REQUEST, "비밀번호는 최소 4글자 이상이어야 합니다."),
    USER_REGISTRATION_FAILED_SHORT_NICKNAME(BAD_REQUEST, "닉네임은 최소 4글자 이상이어야 합니다."),
    USER_REGISTRATION_FAILED_USERNAME_DUPLICATED(BAD_REQUEST, "이미 존재하는 아이디 입니다."),
    USER_REGISTRATION_FAILED_NICKNAME_DUPLICATED(BAD_REQUEST, "이미 존재하는 닉네임 입니다."),

    LOGIN_FAILED_EMPTY_USERNAME(BAD_REQUEST, "아이디는 필수 항목입니다."),
    LOGIN_FAILED_EMPTY_PASSWORD(BAD_REQUEST, "비밀번호는 필수 항목입니다."),

    AUTHENTICATION_FAILED_USER_NOT_EXISTS(NOT_AUTHORIZED, "존재하지 않는 아이디 입니다."),
    AUTHENTICATION_FAILED_WRONG_PASSWORD(NOT_AUTHORIZED, "비밀번호가 틀렸습니다."),

    LOGOUT_FAILED_SESSION_KEY_NOT_FOUND(BAD_REQUEST, "요청에 세션 키가 존재하지 않습니다."),

    POST_NOT_EXISTS(NOT_FOUND, "요청한 게시글이 존재하지 않습니다."),
    POST_CREATE_FAILED_EMPTY_FILE(BAD_REQUEST, "게시글을 작성하려면 파일을 반드시 첨부해야 합니다."),

    PAGE_NOT_ACCESSABLE_NOT_AUTHENTICATED(NOT_AUTHORIZED, "로그인 후에 접근 가능합니다.");

    private final StatusCode statusCode;
    private final String message;

    ErrorCode(StatusCode statusCode, String message) {
        this.statusCode = statusCode;
        this.message = message;
    }

    public StatusCode getStatusCode() {
        return statusCode;
    }

    public String getMessage() {
        return message;
    }
}
