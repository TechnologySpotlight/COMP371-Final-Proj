package comp371.finalproject;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.Sorts;

import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class MongoUserRepository implements UserRepository {
    private final MongoCollection<Document> collection;

    public MongoUserRepository(MongoDatabase database) {
        this.collection = database.getCollection("users");
    }

    @Override
    public User save(User user) {
        Document doc = new Document("_id", user.getUsername())
                .append("fullName", user.getFullName())
                .append("passwordHash", user.getPasswordHash())
                .append("role", user.getRole().name())
                .append("active", user.isActive())
                .append("createdAt", Date.from(user.getCreatedAt()));
        collection.replaceOne(Filters.eq("_id", user.getUsername()), doc, new ReplaceOptions().upsert(true));
        return user;
    }

    @Override
    public Optional<User> findById(String username) {
        return Optional.ofNullable(collection.find(Filters.eq("_id", username)).first()).map(this::toUser);
    }

    @Override
    public List<User> findAll() {
        List<User> result = new ArrayList<>();
        for (Document d : collection.find().sort(Sorts.ascending("_id"))) {
            result.add(toUser(d));
        }
        return result;
    }

    @Override
    public long count() {
        return collection.countDocuments();
    }

    private User toUser(Document d) {
        return UserFactoryRegistry.forRole(Role.valueOf(d.getString("role"))).restore(
                d.getString("_id"),
                d.getString("fullName"),
                d.getString("passwordHash"),
                d.getBoolean("active", true),
                d.getDate("createdAt").toInstant());
    }
}
