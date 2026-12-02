package comp371.finalproject;

import java.time.Instant;

public record TicketEvent(Type type, String ticketId, String ticketTitle, String ticketOwner,
                          String actor, String message, Instant occurredAt) {

    public enum Type { CREATED, UPDATED, STATUS_CHANGED, CLOSED, COMMENTED }

    public static TicketEvent of(Type type, Ticket ticket, String actor, String message) {
        return new TicketEvent(type, ticket.getId(), ticket.getTitle(), ticket.getCreatedBy(),
                actor, message, Instant.now());
    }
}
