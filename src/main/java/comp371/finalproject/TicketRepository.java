package comp371.finalproject;

import java.util.List;

public interface TicketRepository extends Repository<Ticket, String> {
    List<Ticket> findByCreatedBy(String username);
}
