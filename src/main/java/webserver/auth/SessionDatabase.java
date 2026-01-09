package webserver.auth;

import webserver.model.auth.SessionRecord;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SessionDatabase {

    private static Map<String, SessionRecord> sessionRecords = new HashMap<>();

    public static Optional<SessionRecord> findBySessionKey(String sessionKey) {
        if (sessionRecords.containsKey(sessionKey)) {
            return Optional.of(sessionRecords.get(sessionKey));
        }
        return Optional.empty();
    }

    public static void addSessionRecord(String sessionKey, SessionRecord sessionRecord) {
        sessionRecords.put(sessionKey, sessionRecord);
    }

    public static SessionRecord removeSessionRecord(String sessionKey) {
        return sessionRecords.remove(sessionKey);
    }
}
