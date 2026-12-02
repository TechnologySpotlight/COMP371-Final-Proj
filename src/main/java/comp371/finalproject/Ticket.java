package comp371.finalproject;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Ticket {
    private final String id;
    private String title;
    private String description;
    private Priority priority;
    private TicketStatus status;
    private final String createdBy;
    private String assignedTo;
    private String resolution;
    private final Instant createdAt;
    private Instant updatedAt;
    private final List<Comment> comments;

    public Ticket(String id, String title, String description, Priority priority, TicketStatus status,
                  String createdBy, String assignedTo, String resolution,
                  Instant createdAt, Instant updatedAt, List<Comment> comments) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.createdBy = createdBy;
        this.assignedTo = assignedTo;
        this.resolution = resolution;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.comments = new ArrayList<>(comments);
    }

    public static Ticket open(String title, String description, Priority priority, String createdBy) {
        Instant now = Instant.now();
        String id = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Ticket(id, title, description, priority, TicketStatus.OPEN,
                createdBy, null, null, now, now, List.of());
    }

    private void touch() { this.updatedAt = Instant.now(); }

    public void setTitle(String title) { this.title = title; touch(); }
    public void setDescription(String description) { this.description = description; touch(); }
    public void setPriority(Priority priority) { this.priority = priority; touch(); }
    public void setStatus(TicketStatus status) { this.status = status; touch(); }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; touch(); }
    public void setResolution(String resolution) { this.resolution = resolution; touch(); }
    public void addComment(Comment comment) { this.comments.add(comment); touch(); }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Priority getPriority() { return priority; }
    public TicketStatus getStatus() { return status; }
    public String getCreatedBy() { return createdBy; }
    public String getAssignedTo() { return assignedTo; }
    public String getResolution() { return resolution; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<Comment> getComments() { return Collections.unmodifiableList(comments); }
}
