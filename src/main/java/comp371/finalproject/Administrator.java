package comp371.finalproject;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

public class Administrator extends User {
    private static final Set<Permission> PERMISSIONS = EnumSet.of(Permission.MANAGE_USERS);

    public Administrator(String username, String fullName, String passwordHash, boolean active, Instant createdAt) {
        super(username, fullName, passwordHash, active, createdAt);
    }

    @Override public Role getRole() { return Role.ADMINISTRATOR; }
    @Override public Set<Permission> getPermissions() { return PERMISSIONS; }
}
