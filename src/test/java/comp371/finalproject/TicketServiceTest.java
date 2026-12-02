package comp371.finalproject;

import comp371.finalproject.AuthorizationException;
import comp371.finalproject.InMemoryTicketRepository;
import comp371.finalproject.NotFoundException;
import comp371.finalproject.Priority;
import comp371.finalproject.Role;
import comp371.finalproject.Ticket;
import comp371.finalproject.TicketEventPublisher;
import comp371.finalproject.TicketService;
import comp371.finalproject.TicketStatus;
import comp371.finalproject.User;
import comp371.finalproject.UserFactory;
import comp371.finalproject.ValidationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import static org.junit.jupiter.api.Assertions.*;

class TicketServiceTest {
    private TicketService service;
    private User alice, bob, support, admin;

    @BeforeEach
    void setUp() {
        service = new TicketService(new InMemoryTicketRepository(), new TicketEventPublisher());
        alice = UserFactoryRegistry.forRole(Role.STUDENT).create("alice", "Alice", "password123");
        bob = UserFactoryRegistry.forRole(Role.STUDENT).create("bob", "Bob", "password123");
        support = UserFactoryRegistry.forRole(Role.SUPPORT_STAFF).create("sam", "Sam", "password123");
        admin = UserFactoryRegistry.forRole(Role.ADMINISTRATOR).create("root", "Root", "password123");
    }

    @Test
    void studentCreatesOpenTicketOwnedByThem() {
        Ticket t = service.createTicket(alice, "Wi-Fi down", "Library wifi is unreachable", Priority.HIGH);
        assertEquals(TicketStatus.OPEN, t.getStatus());
        assertEquals("alice", t.getCreatedBy());
        assertEquals(Priority.HIGH, t.getPriority());
        assertTrue(t.getId().startsWith("TKT-"));
    }

    @Test
    void priorityDefaultsToMediumAndBlankTitleIsRejected() {
        assertEquals(Priority.MEDIUM, service.createTicket(alice, "Printer", "Jammed", null).getPriority());
        assertThrows(ValidationException.class, () -> service.createTicket(alice, " ", "desc", null));
    }

    @Test
    void onlyStudentsCanCreateTickets() {
        assertThrows(AuthorizationException.class, () -> service.createTicket(admin, "x", "y", null));
        assertThrows(AuthorizationException.class, () -> service.createTicket(support, "x", "y", null));
    }

    @Test
    void studentCanUpdateOwnTicketButNotSomeoneElses() {
        Ticket t = service.createTicket(alice, "Old title", "desc", Priority.LOW);
        service.updateTicket(alice, t.getId(), "New title", null, Priority.URGENT);
        assertEquals("New title", service.getTicket(alice, t.getId()).getTitle());
        assertEquals(Priority.URGENT, service.getTicket(alice, t.getId()).getPriority());
        assertThrows(AuthorizationException.class, () -> service.updateTicket(bob, t.getId(), "Hacked", null, null));
    }

    @Test
    void supportCanUpdateAnyTicketAndStartWork() {
        Ticket t = service.createTicket(alice, "Laptop", "Won't boot", Priority.MEDIUM);
        service.updateTicket(support, t.getId(), null, "Won't boot - black screen", null);
        service.changeStatus(support, t.getId(), TicketStatus.IN_PROGRESS);
        Ticket reloaded = service.getTicket(support, t.getId());
        assertEquals(TicketStatus.IN_PROGRESS, reloaded.getStatus());
        assertEquals("sam", reloaded.getAssignedTo());
    }

    @Test
    void supportClosesTicketWithResolutionAndItBecomesReadOnly() {
        Ticket t = service.createTicket(alice, "Email", "Cannot send", Priority.MEDIUM);
        service.closeTicket(support, t.getId(), "Mailbox quota raised");
        Ticket closed = service.getTicket(alice, t.getId());
        assertEquals(TicketStatus.CLOSED, closed.getStatus());
        assertEquals("Mailbox quota raised", closed.getResolution());
        assertThrows(ValidationException.class, () -> service.updateTicket(alice, t.getId(), "Again", null, null));
        assertThrows(ValidationException.class, () -> service.closeTicket(support, t.getId(), "twice"));
        assertThrows(ValidationException.class, () -> service.changeStatus(support, t.getId(), TicketStatus.OPEN));
    }

    @Test
    void closingRequiresResolutionAndStudentsCannotClose() {
        Ticket t = service.createTicket(alice, "VPN", "Fails", Priority.LOW);
        assertThrows(ValidationException.class, () -> service.closeTicket(support, t.getId(), "  "));
        assertThrows(AuthorizationException.class, () -> service.closeTicket(alice, t.getId(), "I fixed it"));
        assertEquals(TicketStatus.OPEN, service.getTicket(support, t.getId()).getStatus());
    }

    @Test
    void studentsSeeOnlyTheirOwnTicketsWhileSupportSeesAll() {
        service.createTicket(alice, "A1", "d", null);
        service.createTicket(bob, "B1", "d", null);
        Ticket b2 = service.createTicket(bob, "B2", "d", null);
        service.closeTicket(support, b2.getId(), "done");

        assertEquals(1, service.listTickets(alice, null).size());
        assertEquals(2, service.listTickets(bob, null).size());
        assertEquals(3, service.listTickets(support, null).size());
        assertEquals(1, service.listTickets(support, TicketStatus.CLOSED).size());
        assertThrows(AuthorizationException.class, () -> service.listTickets(admin, null));
        assertThrows(AuthorizationException.class, () -> service.getTicket(alice, b2.getId()));
    }

    @Test
    void commentsAreStoredAndUnknownTicketsReported() {
        Ticket t = service.createTicket(alice, "Proj", "d", null);
        service.addComment(support, t.getId(), "Please send a screenshot");
        service.addComment(alice, t.getId(), "Attached");
        assertEquals(2, service.getTicket(alice, t.getId()).getComments().size());
        assertThrows(AuthorizationException.class, () -> service.addComment(bob, t.getId(), "me too"));
        assertThrows(NotFoundException.class, () -> service.getTicket(support, "TKT-NOPE"));
    }

    @Test
    void deactivatedUserCannotActOnTickets() {
        alice.setActive(false);
        assertThrows(AuthorizationException.class, () -> service.createTicket(alice, "x", "y", null));
    }
}
