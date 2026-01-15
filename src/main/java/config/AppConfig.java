package config;

import db.CommentDatabase;
import db.impl.CommentH2Database;
import db.impl.PostH2Database;
import db.PostDatabase;
import db.UserDatabase;
import db.impl.UserMemoryDatabase;
import security.AuthenticationGate;

public class AppConfig {

    public static AuthenticationGate getAuthenticationGate(UserDatabase userDatabase) {
        return new AuthenticationGate(userDatabase);
    }

    public static PostDatabase getPostDatabase() {
        return new PostH2Database();
    }

    public static UserDatabase getUserDatabase() {
        return new UserMemoryDatabase();
    }

    public static CommentDatabase getCommentDatabase() {
        return new CommentH2Database();
    }
}
