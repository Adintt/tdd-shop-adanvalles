package org.kata.store.repository;

import org.kata.store.domain.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> storage = new HashMap<>();

    @Override
    public boolean existsById(long id) {
        return storage.containsKey(id);
    }

    @Override
    public Optional<User> findById(long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public User save(User user) {
        storage.put(user.getId(), user);
        return user;
    }
}