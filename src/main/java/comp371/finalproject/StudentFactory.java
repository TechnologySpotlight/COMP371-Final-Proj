package comp371.finalproject;

import java.time.Instant;

public class StudentFactory extends UserFactory {
    @Override
    public Role getRole() { return Role.STUDENT; }

    @Override
    protected User createUser(String username, String fullName, String passwordHash,
                              boolean active, Instant createdAt) {
        return new Student(username, fullName, passwordHash, active, createdAt);
    }
}
