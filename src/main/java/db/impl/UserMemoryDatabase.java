package db.impl;

import db.UserDatabase;
import model.User;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UserMemoryDatabase implements UserDatabase {
    private final Map<String, User> users = new HashMap<>();

    public void addUser(User user) {
        users.put(user.getUserId(), user);
    }

    public Optional<User> findUserById(String userId) {
        if (users.containsKey(userId)) {
            return Optional.of(users.get(userId));
        }
        return Optional.empty();
    }

    public Optional<User> findUserByNickname(String nickname) {
        for (User user : users.values()) {
            if (user.getName().equals(nickname)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public Collection<User> findAll() {
        return users.values();
    }

    public void clear() {
        users.clear();
    }
}
