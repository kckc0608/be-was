package webserver.auth;

import webserver.model.auth.SessionRecord;
import model.User;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static webserver.constant.WebServerConstant.SESSION_TIMEOUT;

public class SessionManager {

    public static String createSession(User user) {
        String key = UUID.randomUUID().toString();
        SessionRecord sessionRecord = new SessionRecord(
                LocalDateTime.now().plusSeconds(SESSION_TIMEOUT), user.getUserId());

        SessionDatabase.addSessionRecord(key, sessionRecord);
        return key;
    }

    public static void deleteSession(String sessionKey) {
        SessionDatabase.removeSessionRecord(sessionKey);
    }

    public static Optional<SessionRecord> getSession(String sessionKey) {
        return SessionDatabase.findBySessionKey(sessionKey);
    }
}
