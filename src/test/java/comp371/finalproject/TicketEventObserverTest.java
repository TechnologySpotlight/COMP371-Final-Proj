package comp371.finalproject;

import comp371.finalproject.InMemoryTicketRepository;
import comp371.finalproject.NotificationListener;
import comp371.finalproject.Priority;
import comp371.finalproject.Role;
import comp371.finalproject.Ticket;
import comp371.finalproject.TicketEvent;
import comp371.finalproject.TicketEventPublisher;
import comp371.finalproject.TicketService;
import comp371.finalproject.User;
import comp371.finalproject.UserFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TicketEventObserverTest {
    private TicketEventPublisher publisher;
    private TicketService service;
    private List<TicketEvent> received;
    private User alice, support;

    @BeforeEach
    void setUp() {
        publisher = new TicketEventPublisher();
        received = new ArrayList<>();
        publisher.subscribe(received::add);
        service = new TicketService(new InMemoryTicketRepository(), publisher);
        alice = UserFactoryRegistry.forRole(Role.STUDENT).create("alice", "Alice", "password123");
        support = UserFactoryRegistry.forRole(Role.SUPPORT_STAFF).create("sam", "Sam", "password123");
    }

    @Test
    void listenersReceiveEventsForEachTicketAction() {
        Ticket t = service.createTicket(alice, "Wi-Fi", "Down", Priority.HIGH);
        service.addComment(support, t.getId(), "Looking into it");
        service.closeTicket(support, t.getId(), "Router rebooted");

        assertEquals(List.of(TicketEvent.Type.CREATED, TicketEvent.Type.COMMENTED, TicketEvent.Type.CLOSED),
                received.stream().map(TicketEvent::type).toList());
        assertEquals("sam", received.get(2).actor());
    }

    @Test
    void failedOperationsPublishNothing() {
        assertThrows(RuntimeException.class, () -> service.createTicket(alice, "", "d", null));
        assertTrue(received.isEmpty());
    }

    @Test
    void failingListenerDoesNotBreakOthersOrTheOperation() {
        publisher.subscribe(e -> { throw new IllegalStateException("boom"); });
        List<TicketEvent> second = new ArrayList<>();
        publisher.subscribe(second::add);

        Ticket t = service.createTicket(alice, "Printer", "Jam", null);
        assertNotNull(t.getId());
        assertEquals(1, received.size());
        assertEquals(1, second.size());
    }

    @Test
    void unsubscribedListenerStopsReceivingEvents() {
        List<TicketEvent> temp = new ArrayList<>();
        var listener = (comp371.finalproject.TicketEventListener) temp::add;
        publisher.subscribe(listener);
        service.createTicket(alice, "One", "d", null);
        publisher.unsubscribe(listener);
        service.createTicket(alice, "Two", "d", null);
        assertEquals(1, temp.size());
        assertEquals(2, received.size());
    }

    @Test
    void notificationListenerAlertsOwnerWhenSomeoneElseActs() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        publisher.subscribe(new NotificationListener(new PrintStream(buffer)));
        Ticket t = service.createTicket(alice, "Email", "Broken", null);
        service.closeTicket(support, t.getId(), "Fixed");
        String output = buffer.toString();
        assertTrue(output.contains("support-team"));
        assertTrue(output.contains("-> alice"));
    }
}
