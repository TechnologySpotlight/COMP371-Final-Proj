package comp371.finalproject;

public enum TicketStatus {
    OPEN, IN_PROGRESS, CLOSED;

    public boolean canTransitionTo(TicketStatus next) {
        return switch (this) {
            case OPEN -> next == IN_PROGRESS || next == CLOSED;
            case IN_PROGRESS -> next == OPEN || next == CLOSED;
            case CLOSED -> false;
        };
    }
}
