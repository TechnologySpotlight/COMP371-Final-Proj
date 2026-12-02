package comp371.finalproject;

import java.util.List;

public class UserService {
    public static final String DEFAULT_ADMIN_USERNAME = "admin";
    public static final String DEFAULT_ADMIN_PASSWORD = "ChangeMe123";

    private final UserRepository users;

    public UserService(UserRepository users) { this.users = users; }

    public User createUser(User actor, Role role, String username, String fullName, String password) {
        requireAdmin(actor);
        return persistNew(role, username, fullName, password);
    }

    public User registerStudent(String username, String fullName, String password) {
        return persistNew(Role.STUDENT, username, fullName, password);
    }

    public void deactivateUser(User actor, String username) {
        requireAdmin(actor);
        User target = find(username);
        if (target.getUsername().equals(actor.getUsername())) {
            throw new ValidationException("You cannot deactivate your own account.");
        }
        if (!target.isActive()) {
            throw new ValidationException("User '" + target.getUsername() + "' is already deactivated.");
        }
        target.setActive(false);
        users.save(target);
    }

    public void reactivateUser(User actor, String username) {
        requireAdmin(actor);
        User target = find(username);
        if (target.isActive()) {
            throw new ValidationException("User '" + target.getUsername() + "' is already active.");
        }
        target.setActive(true);
        users.save(target);
    }

    public List<User> listUsers(User actor) {
        requireAdmin(actor);
        return users.findAll();
    }

    public boolean ensureDefaultAdmin() {
        if (users.count() > 0) {
            return false;
        }
        persistNew(Role.ADMINISTRATOR, DEFAULT_ADMIN_USERNAME, "Default Administrator", DEFAULT_ADMIN_PASSWORD);
        return true;
    }

    private User persistNew(Role role, String username, String fullName, String password) {
        User user = UserFactoryRegistry.forRole(role).create(username, fullName, password);
        if (users.findById(user.getUsername()).isPresent()) {
            throw new ValidationException("Username '" + user.getUsername() + "' is already taken.");
        }
        return users.save(user);
    }

    private User find(String username) {
        return users.findById(UserFactory.normalizeUsername(username))
                .orElseThrow(() -> new NotFoundException("No user named '" + username + "'."));
    }

    private void requireAdmin(User actor) {
        if (actor == null || !actor.isActive() || !actor.hasPermission(Permission.MANAGE_USERS)) {
            throw new AuthorizationException("Only administrators can manage user accounts.");
        }
    }
}
