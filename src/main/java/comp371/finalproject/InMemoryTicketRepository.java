package comp371.finalproject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTicketRepository implements TicketRepository {
    private final Map<String, Ticket> store = new LinkedHashMap<>();

    @Override public Ticket save(Ticket ticket) { store.put(ticket.getId(), ticket); return ticket; }
    @Override public Optional<Ticket> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Ticket> findAll() { return new ArrayList<>(store.values()); }

    @Override
    public List<Ticket> findByCreatedBy(String username) {
        return store.values().stream().filter(t -> t.getCreatedBy().equals(username)).toList();
    }
}
