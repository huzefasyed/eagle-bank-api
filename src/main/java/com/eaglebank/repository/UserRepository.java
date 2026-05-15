package com.eaglebank.repository;

import com.eaglebank.domain.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class UserRepository {

    private final ConcurrentMap<String, User> usersById = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, String> userIdByEmail = new ConcurrentHashMap<>();

    public User save(User user) {
        usersById.put(user.getId(), user);
        userIdByEmail.put(user.getEmail().toLowerCase(), user.getId());
        return user;
    }

    public Optional<User> findById(String id) {
        return Optional.ofNullable(usersById.get(id));
    }

    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        String id = userIdByEmail.get(email.toLowerCase());
        return id == null ? Optional.empty() : findById(id);
    }

    public boolean existsByEmail(String email) {
        return email != null && userIdByEmail.containsKey(email.toLowerCase());
    }

    public void deleteById(String id) {
        User removed = usersById.remove(id);
        if (removed != null) {
            userIdByEmail.remove(removed.getEmail().toLowerCase());
        }
    }
}
