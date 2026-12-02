package comp371.finalproject;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class TicketEventPublisher {
    private final List<TicketEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(TicketEventListener listener) { listeners.add(listener); }

    public void unsubscribe(TicketEventListener listener) { listeners.remove(listener); }

    public void publish(TicketEvent event) {
        for (TicketEventListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (RuntimeException e) {
                System.err.println("Listener " + listener.getClass().getSimpleName() + " failed: " + e.getMessage());
            }
        }
    }
}
