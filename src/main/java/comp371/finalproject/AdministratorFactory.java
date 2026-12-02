package comp371.finalproject;

import java.time.Instant;

public class AdministratorFactory extends UserFactory {
    @Override
    public Role getRole() { return Role.ADMINISTRATOR; }

    @Override
    protected User createUser(String username, String fullName, String passwordHash,
                              boolean active, Instant createdAt) {
        return new Administrator(username, fullName, passwordHash, active, createdAt);
    }
}
