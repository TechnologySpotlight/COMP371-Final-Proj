package comp371.finalproject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class AuditLogListener implements TicketEventListener {
    private final Path file;

    public AuditLogListener(Path file) { this.file = file; }

    @Override
    public void onEvent(TicketEvent e) {
        String line = String.format("%s | %s | %s | by %s | %s%s",
                e.occurredAt(), e.type(), e.ticketId(), e.actor(), e.message(), System.lineSeparator());
        try {
            Files.writeString(file, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not write audit log", ex);
        }
    }
}
