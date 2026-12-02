package comp371.finalproject;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

public class SupportStaff extends User {
    private static final Set<Permission> PERMISSIONS = EnumSet.of(
            Permission.VIEW_ALL_TICKETS, Permission.UPDATE_ANY_TICKET,
            Permission.CLOSE_TICKET, Permission.COMMENT);

    public SupportStaff(String username, String fullName, String passwordHash, boolean active, Instant createdAt) {
        super(username, fullName, passwordHash, active, createdAt);
    }

    @Override public Role getRole() { return Role.SUPPORT_STAFF; }
    @Override public Set<Permission> getPermissions() { return PERMISSIONS; }
}
