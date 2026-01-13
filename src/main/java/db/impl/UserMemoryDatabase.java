package db.impl;

import db.UserDatabase;
import model.User;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class UserMemoryDatabase implements UserDatabase {
    private final Map<String, User> users = new HashMap<>();

    public void addUser(User user) {
        users.put(user.getUserId(), user);
    }

    public User findUserById(String userId) {
        return users.get(userId);
    }

    public Collection<User> findAll() {
        return users.values();
    }

    public void clear() {
        users.clear();
    }
}
