package comp371.finalproject;

public class AuthService {
    private final UserRepository users;

    public AuthService(UserRepository users) { this.users = users; }

    public User login(String username, String password) {
        User user = users.findById(UserFactory.normalizeUsername(username))
                .orElseThrow(() -> new ValidationException("Invalid username or password."));
        if (!PasswordHasher.verify(password, user.getPasswordHash())) {
            throw new ValidationException("Invalid username or password.");
        }
        if (!user.isActive()) {
            throw new AuthorizationException("This account has been deactivated. Contact an administrator.");
        }
        return user;
    }
}
