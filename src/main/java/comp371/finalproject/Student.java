package comp371.finalproject;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

public class Student extends User {
    private static final Set<Permission> PERMISSIONS = EnumSet.of(
            Permission.CREATE_TICKET, Permission.VIEW_OWN_TICKETS,
            Permission.UPDATE_OWN_TICKET, Permission.COMMENT);

    public Student(String username, String fullName, String passwordHash, boolean active, Instant createdAt) {
        super(username, fullName, passwordHash, active, createdAt);
    }

    @Override public Role getRole() { return Role.STUDENT; }
    @Override public Set<Permission> getPermissions() { return PERMISSIONS; }
}
