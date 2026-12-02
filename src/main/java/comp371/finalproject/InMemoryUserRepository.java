package comp371.finalproject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> store = new LinkedHashMap<>();

    @Override public User save(User user) { store.put(user.getUsername(), user); return user; }
    @Override public Optional<User> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<User> findAll() { return new ArrayList<>(store.values()); }
    @Override public long count() { return store.size(); }
}
