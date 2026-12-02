package comp371.finalproject;

import java.time.Instant;
import java.util.List;

public class TicketService {
    private final TicketRepository tickets;
    private final TicketEventPublisher publisher;

    public TicketService(TicketRepository tickets, TicketEventPublisher publisher) {
        this.tickets = tickets;
        this.publisher = publisher;
    }

    public Ticket createTicket(User actor, String title, String description, Priority priority) {
        require(actor, Permission.CREATE_TICKET, "Only students can create tickets.");
        requireText(title, "Title", 100);
        requireText(description, "Description", 2000);
        Ticket ticket = Ticket.open(title.trim(), description.trim(),
                priority == null ? Priority.MEDIUM : priority, actor.getUsername());
        tickets.save(ticket);
        publisher.publish(TicketEvent.of(TicketEvent.Type.CREATED, ticket, actor.getUsername(),
                "was created (" + ticket.getPriority() + ")"));
        return ticket;
    }

    public Ticket updateTicket(User actor, String ticketId, String title, String description, Priority priority) {
        Ticket ticket = load(ticketId);
        boolean canUpdateAny = isActive(actor) && actor.hasPermission(Permission.UPDATE_ANY_TICKET);
        boolean canUpdateOwn = isActive(actor) && actor.hasPermission(Permission.UPDATE_OWN_TICKET)
                && ticket.getCreatedBy().equals(actor.getUsername());
        if (!canUpdateAny && !canUpdateOwn) {
            throw new AuthorizationException("You are not allowed to update ticket " + ticketId + ".");
        }
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new ValidationException("Ticket " + ticketId + " is closed and can no longer be updated.");
        }
        if (title == null && description == null && priority == null) {
            throw new ValidationException("Nothing to update.");
        }
        if (title != null) { requireText(title, "Title", 100); ticket.setTitle(title.trim()); }
        if (description != null) { requireText(description, "Description", 2000); ticket.setDescription(description.trim()); }
        if (priority != null) { ticket.setPriority(priority); }
        tickets.save(ticket);
        publisher.publish(TicketEvent.of(TicketEvent.Type.UPDATED, ticket, actor.getUsername(), "was updated"));
        return ticket;
    }

    public Ticket changeStatus(User actor, String ticketId, TicketStatus newStatus) {
        require(actor, Permission.UPDATE_ANY_TICKET, "Only support staff can change ticket status.");
        if (newStatus == TicketStatus.CLOSED) {
            throw new ValidationException("Use the close action so a resolution can be recorded.");
        }
        Ticket ticket = load(ticketId);
        if (!ticket.getStatus().canTransitionTo(newStatus)) {
            throw new ValidationException("Cannot move ticket from " + ticket.getStatus() + " to " + newStatus + ".");
        }
        ticket.setStatus(newStatus);
        if (newStatus == TicketStatus.IN_PROGRESS && ticket.getAssignedTo() == null) {
            ticket.setAssignedTo(actor.getUsername());
        }
        tickets.save(ticket);
        publisher.publish(TicketEvent.of(TicketEvent.Type.STATUS_CHANGED, ticket, actor.getUsername(),
                "is now " + newStatus));
        return ticket;
    }

    public Ticket closeTicket(User actor, String ticketId, String resolution) {
        require(actor, Permission.CLOSE_TICKET, "Only support staff can close tickets.");
        requireText(resolution, "Resolution", 2000);
        Ticket ticket = load(ticketId);
        if (!ticket.getStatus().canTransitionTo(TicketStatus.CLOSED)) {
            throw new ValidationException("Ticket " + ticketId + " is already closed.");
        }
        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setResolution(resolution.trim());
        if (ticket.getAssignedTo() == null) {
            ticket.setAssignedTo(actor.getUsername());
        }
        tickets.save(ticket);
        publisher.publish(TicketEvent.of(TicketEvent.Type.CLOSED, ticket, actor.getUsername(),
                "was closed: " + ticket.getResolution()));
        return ticket;
    }

    public Ticket addComment(User actor, String ticketId, String text) {
        require(actor, Permission.COMMENT, "You are not allowed to comment on tickets.");
        requireText(text, "Comment", 1000);
        Ticket ticket = load(ticketId);
        requireVisible(actor, ticket);
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new ValidationException("Ticket " + ticketId + " is closed.");
        }
        ticket.addComment(new Comment(actor.getUsername(), text.trim(), Instant.now()));
        tickets.save(ticket);
        publisher.publish(TicketEvent.of(TicketEvent.Type.COMMENTED, ticket, actor.getUsername(),
                "has a new comment from " + actor.getUsername()));
        return ticket;
    }

    public List<Ticket> listTickets(User actor, TicketStatus statusFilter) {
        List<Ticket> result;
        if (isActive(actor) && actor.hasPermission(Permission.VIEW_ALL_TICKETS)) {
            result = tickets.findAll();
        } else if (isActive(actor) && actor.hasPermission(Permission.VIEW_OWN_TICKETS)) {
            result = tickets.findByCreatedBy(actor.getUsername());
        } else {
            throw new AuthorizationException("You are not allowed to view tickets.");
        }
        return statusFilter == null ? result
                : result.stream().filter(t -> t.getStatus() == statusFilter).toList();
    }

    public Ticket getTicket(User actor, String ticketId) {
        Ticket ticket = load(ticketId);
        requireVisible(actor, ticket);
        return ticket;
    }

    private Ticket load(String id) {
        String key = id == null ? "" : id.trim().toUpperCase();
        return tickets.findById(key).orElseThrow(() -> new NotFoundException("Ticket '" + id + "' not found."));
    }

    private boolean isActive(User actor) { return actor != null && actor.isActive(); }

    private void require(User actor, Permission permission, String message) {
        if (!isActive(actor) || !actor.hasPermission(permission)) {
            throw new AuthorizationException(message);
        }
    }

    private void requireVisible(User actor, Ticket ticket) {
        boolean all = isActive(actor) && actor.hasPermission(Permission.VIEW_ALL_TICKETS);
        boolean own = isActive(actor) && actor.hasPermission(Permission.VIEW_OWN_TICKETS)
                && ticket.getCreatedBy().equals(actor.getUsername());
        if (!all && !own) {
            throw new AuthorizationException("You are not allowed to access ticket " + ticket.getId() + ".");
        }
    }

    private void requireText(String value, String field, int max) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " is required.");
        }
        if (value.trim().length() > max) {
            throw new ValidationException(field + " must be at most " + max + " characters.");
        }
    }
}
