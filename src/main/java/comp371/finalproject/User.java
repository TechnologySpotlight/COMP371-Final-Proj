package comp371.finalproject;

import java.time.Instant;
import java.util.Set;

public abstract class User {
    private final String username;
    private final String fullName;
    private final String passwordHash;
    private boolean active;
    private final Instant createdAt;

    protected User(String username, String fullName, String passwordHash, boolean active, Instant createdAt) {
        this.username = username;
        this.fullName = fullName;
        this.passwordHash = passwordHash;
        this.active = active;
        this.createdAt = createdAt;
    }

    public abstract Role getRole();

    public abstract Set<Permission> getPermissions();

    public boolean hasPermission(Permission permission) {
        return getPermissions().contains(permission);
    }

    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
}
