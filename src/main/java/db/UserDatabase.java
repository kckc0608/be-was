package db;

import model.User;

import java.util.Collection;
import java.util.Optional;

public interface UserDatabase {
    void addUser(User user);
    Optional<User> findUserById(String userId);
    Optional<User> findUserByNickname(String nickname);
    Collection<User> findAll();
    void clear();
}
