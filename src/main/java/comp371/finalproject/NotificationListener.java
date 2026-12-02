package comp371.finalproject;

import java.io.PrintStream;

public class NotificationListener implements TicketEventListener {
    private final PrintStream out;

    public NotificationListener(PrintStream out) { this.out = out; }

    @Override
    public void onEvent(TicketEvent e) {
        if (e.type() == TicketEvent.Type.CREATED) {
            out.printf("[NOTIFY] -> support-team: new ticket %s \"%s\" from %s%n",
                    e.ticketId(), e.ticketTitle(), e.ticketOwner());
        } else if (!e.actor().equals(e.ticketOwner())) {
            out.printf("[NOTIFY] -> %s: ticket %s %s%n", e.ticketOwner(), e.ticketId(), e.message());
        }
    }
}
