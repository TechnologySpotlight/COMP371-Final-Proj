package comp371.finalproject;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.Sorts;

import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class MongoTicketRepository implements TicketRepository {
    private final MongoCollection<Document> collection;

    public MongoTicketRepository(MongoDatabase database) {
        this.collection = database.getCollection("tickets");
    }

    @Override
    public Ticket save(Ticket t) {
        List<Document> comments = t.getComments().stream()
                .map(c -> new Document("author", c.author())
                        .append("text", c.text())
                        .append("createdAt", Date.from(c.createdAt())))
                .toList();
        Document doc = new Document("_id", t.getId())
                .append("title", t.getTitle())
                .append("description", t.getDescription())
                .append("priority", t.getPriority().name())
                .append("status", t.getStatus().name())
                .append("createdBy", t.getCreatedBy())
                .append("assignedTo", t.getAssignedTo())
                .append("resolution", t.getResolution())
                .append("createdAt", Date.from(t.getCreatedAt()))
                .append("updatedAt", Date.from(t.getUpdatedAt()))
                .append("comments", comments);
        collection.replaceOne(Filters.eq("_id", t.getId()), doc, new ReplaceOptions().upsert(true));
        return t;
    }

    @Override
    public Optional<Ticket> findById(String id) {
        return Optional.ofNullable(collection.find(Filters.eq("_id", id)).first()).map(this::toTicket);
    }

    @Override
    public List<Ticket> findAll() {
        return query(new Document());
    }

    @Override
    public List<Ticket> findByCreatedBy(String username) {
        return query(Filters.eq("createdBy", username));
    }

    private List<Ticket> query(Bson filter) {
        List<Ticket> result = new ArrayList<>();
        for (Document d : collection.find(filter).sort(Sorts.descending("createdAt"))) {
            result.add(toTicket(d));
        }
        return result;
    }

    private Ticket toTicket(Document d) {
        List<Comment> comments = new ArrayList<>();
        for (Document c : d.getList("comments", Document.class, List.of())) {
            comments.add(new Comment(c.getString("author"), c.getString("text"), c.getDate("createdAt").toInstant()));
        }
        return new Ticket(
                d.getString("_id"),
                d.getString("title"),
                d.getString("description"),
                Priority.valueOf(d.getString("priority")),
                TicketStatus.valueOf(d.getString("status")),
                d.getString("createdBy"),
                d.getString("assignedTo"),
                d.getString("resolution"),
                d.getDate("createdAt").toInstant(),
                d.getDate("updatedAt").toInstant(),
                comments);
    }
}
