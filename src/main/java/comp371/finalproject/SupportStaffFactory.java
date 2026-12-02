package comp371.finalproject;

import java.time.Instant;

public class SupportStaffFactory extends UserFactory {
    @Override
    public Role getRole() { return Role.SUPPORT_STAFF; }

    @Override
    protected User createUser(String username, String fullName, String passwordHash,
                              boolean active, Instant createdAt) {
        return new SupportStaff(username, fullName, passwordHash, active, createdAt);
    }
}
