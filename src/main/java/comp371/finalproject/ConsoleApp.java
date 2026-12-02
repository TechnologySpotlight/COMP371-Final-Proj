package comp371.finalproject;

import java.io.Console;
import java.io.PrintStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private static class InputClosed extends RuntimeException { }

    private final Scanner in;
    private final PrintStream out;
    private final AuthService auth;
    private final UserService userService;
    private final TicketService ticketService;

    public ConsoleApp(Scanner in, PrintStream out, AuthService auth,
                      UserService userService, TicketService ticketService) {
        this.in = in;
        this.out = out;
        this.auth = auth;
        this.userService = userService;
        this.ticketService = ticketService;
    }

    public void run() {
        try {
            while (true) {
                out.println("\n=== UFV IT Ticketing System ===");
                out.println("1) Login");
                out.println("2) Register as a student");
                out.println("0) Exit");
                switch (ask("Choose")) {
                    case "1" -> login();
                    case "2" -> register();
                    case "0" -> { out.println("Goodbye."); return; }
                    default -> out.println("Invalid option.");
                }
            }
        } catch (InputClosed e) {
            out.println("\nInput closed. Goodbye.");
        }
    }

    private void login() {
        try {
            User user = auth.login(ask("Username"), askPassword("Password"));
            out.printf("%nWelcome, %s (%s).%n", user.getFullName(), user.getRole());
            session(user);
        } catch (TicketingException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    private void register() {
        try {
            String username = ask("Choose a username");
            String fullName = ask("Full name");
            String password = askPassword("Password (min 8 characters)");
            userService.registerStudent(username, fullName, password);
            out.println("Account created. You can now log in.");
        } catch (TicketingException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    private void session(User user) {
        boolean stay = true;
        while (stay) {
            try {
                stay = switch (user.getRole()) {
                    case STUDENT -> studentMenu(user);
                    case SUPPORT_STAFF -> supportMenu(user);
                    case ADMINISTRATOR -> adminMenu(user);
                };
            } catch (TicketingException e) {
                out.println("Error: " + e.getMessage());
            }
        }
        out.println("Logged out.");
    }

    private boolean studentMenu(User user) {
        out.println("\n--- Student menu ---");
        out.println("1) Create a ticket");
        out.println("2) View my tickets");
        out.println("3) View ticket details");
        out.println("4) Update one of my tickets");
        out.println("5) Add a comment to one of my tickets");
        out.println("0) Logout");
        switch (ask("Choose")) {
            case "1" -> {
                String title = ask("Title");
                String description = ask("Description");
                Priority p = parseEnum(Priority.class, ask("Priority (LOW/MEDIUM/HIGH/URGENT) [MEDIUM]"), Priority.MEDIUM);
                Ticket t = ticketService.createTicket(user, title, description, p);
                out.println("Ticket created with id " + t.getId());
            }
            case "2" -> printTickets(ticketService.listTickets(user, null));
            case "3" -> printDetails(ticketService.getTicket(user, ask("Ticket id")));
            case "4" -> updateTicket(user);
            case "5" -> {
                ticketService.addComment(user, ask("Ticket id"), ask("Comment"));
                out.println("Comment added.");
            }
            case "0" -> { return false; }
            default -> out.println("Invalid option.");
        }
        return true;
    }

    private boolean supportMenu(User user) {
        out.println("\n--- Support staff menu ---");
        out.println("1) View all tickets (optionally filter by status)");
        out.println("2) View ticket details");
        out.println("3) Update ticket (title / description / priority)");
        out.println("4) Change status (OPEN / IN_PROGRESS)");
        out.println("5) Close ticket with resolution");
        out.println("6) Add a comment");
        out.println("0) Logout");
        switch (ask("Choose")) {
            case "1" -> {
                TicketStatus filter = parseEnum(TicketStatus.class, ask("Status filter (OPEN/IN_PROGRESS/CLOSED, blank = all)"), null);
                printTickets(ticketService.listTickets(user, filter));
            }
            case "2" -> printDetails(ticketService.getTicket(user, ask("Ticket id")));
            case "3" -> updateTicket(user);
            case "4" -> {
                String id = ask("Ticket id");
                TicketStatus s = parseEnum(TicketStatus.class, ask("New status (OPEN/IN_PROGRESS)"), null);
                if (s == null) throw new ValidationException("A status is required.");
                ticketService.changeStatus(user, id, s);
                out.println("Status updated.");
            }
            case "5" -> {
                ticketService.closeTicket(user, ask("Ticket id"), ask("Resolution"));
                out.println("Ticket closed.");
            }
            case "6" -> {
                ticketService.addComment(user, ask("Ticket id"), ask("Comment"));
                out.println("Comment added.");
            }
            case "0" -> { return false; }
            default -> out.println("Invalid option.");
        }
        return true;
    }

    private boolean adminMenu(User user) {
        out.println("\n--- Administrator menu ---");
        out.println("1) Create a user account");
        out.println("2) List users");
        out.println("3) Deactivate a user");
        out.println("4) Reactivate a user");
        out.println("0) Logout");
        switch (ask("Choose")) {
            case "1" -> {
                out.println("Role: 1) Student  2) Support staff  3) Administrator");
                Role role = switch (ask("Choose role")) {
                    case "1" -> Role.STUDENT;
                    case "2" -> Role.SUPPORT_STAFF;
                    case "3" -> Role.ADMINISTRATOR;
                    default -> throw new ValidationException("Invalid role choice.");
                };
                User created = userService.createUser(user, role, ask("Username"), ask("Full name"),
                        askPassword("Password (min 8 characters)"));
                out.println("Created " + created.getRole() + " account '" + created.getUsername() + "'.");
            }
            case "2" -> {
                out.printf("%-20s %-16s %-8s %s%n", "USERNAME", "ROLE", "ACTIVE", "FULL NAME");
                for (User u : userService.listUsers(user)) {
                    out.printf("%-20s %-16s %-8s %s%n", u.getUsername(), u.getRole(),
                            u.isActive() ? "yes" : "NO", u.getFullName());
                }
            }
            case "3" -> {
                userService.deactivateUser(user, ask("Username to deactivate"));
                out.println("User deactivated.");
            }
            case "4" -> {
                userService.reactivateUser(user, ask("Username to reactivate"));
                out.println("User reactivated.");
            }
            case "0" -> { return false; }
            default -> out.println("Invalid option.");
        }
        return true;
    }

    private void updateTicket(User user) {
        String id = ask("Ticket id");
        out.println("Leave a field blank to keep its current value.");
        String title = blankToNull(ask("New title"));
        String description = blankToNull(ask("New description"));
        Priority priority = parseEnum(Priority.class, ask("New priority (LOW/MEDIUM/HIGH/URGENT)"), null);
        ticketService.updateTicket(user, id, title, description, priority);
        out.println("Ticket updated.");
    }

    private void printTickets(List<Ticket> tickets) {
        if (tickets.isEmpty()) {
            out.println("No tickets found.");
            return;
        }
        out.printf("%-13s %-12s %-8s %-14s %-12s %s%n", "ID", "STATUS", "PRIORITY", "CREATED BY", "ASSIGNED", "TITLE");
        for (Ticket t : tickets) {
            out.printf("%-13s %-12s %-8s %-14s %-12s %s%n", t.getId(), t.getStatus(), t.getPriority(),
                    t.getCreatedBy(), t.getAssignedTo() == null ? "-" : t.getAssignedTo(), t.getTitle());
        }
    }

    private void printDetails(Ticket t) {
        out.println("\nTicket      : " + t.getId());
        out.println("Title       : " + t.getTitle());
        out.println("Status      : " + t.getStatus() + "   Priority: " + t.getPriority());
        out.println("Created by  : " + t.getCreatedBy() + " at " + FMT.format(t.getCreatedAt()));
        out.println("Assigned to : " + (t.getAssignedTo() == null ? "-" : t.getAssignedTo()));
        out.println("Updated     : " + FMT.format(t.getUpdatedAt()));
        out.println("Description : " + t.getDescription());
        if (t.getResolution() != null) {
            out.println("Resolution  : " + t.getResolution());
        }
        if (!t.getComments().isEmpty()) {
            out.println("Comments:");
            for (Comment c : t.getComments()) {
                out.printf("  [%s] %s: %s%n", FMT.format(c.createdAt()), c.author(), c.text());
            }
        }
    }

    private String ask(String label) {
        out.print(label + ": ");
        out.flush();
        if (!in.hasNextLine()) {
            throw new InputClosed();
        }
        return in.nextLine().trim();
    }

    private String askPassword(String label) {
        Console console = System.console();
        if (console != null) {
            char[] pw = console.readPassword("%s: ", label);
            if (pw == null) throw new InputClosed();
            return new String(pw);
        }
        return ask(label);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String input, E defaultValue) {
        if (input == null || input.isBlank()) {
            return defaultValue;
        }
        try {
            return Enum.valueOf(type, input.trim().toUpperCase().replace(' ', '_'));
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid value '" + input + "'. Allowed: "
                    + Arrays.toString(type.getEnumConstants()));
        }
    }
}
