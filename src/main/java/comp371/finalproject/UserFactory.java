package comp371.finalproject;

import java.time.Instant;
import java.util.Locale;
import java.util.regex.Pattern;

import java.time.Instant;
import java.util.Locale;
import java.util.regex.Pattern;

public abstract class UserFactory {
    public static final int MIN_PASSWORD_LENGTH = 8;
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9._-]{3,30}$");
    public abstract Role getRole();
    protected abstract User createUser(String username, String fullName, String passwordHash,
                                       boolean active, Instant createdAt);

    public final User create(String username, String fullName, String rawPassword) {
        if (username == null || !USERNAME.matcher(username.trim()).matches()) {
            throw new ValidationException("Username must be 3-30 characters (letters, digits, '.', '_' or '-').");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Full name is required.");
        }
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        return createUser(normalizeUsername(username), fullName.trim(),
                PasswordHasher.hash(rawPassword), true, Instant.now());
    }

    public final User restore(String username, String fullName, String passwordHash,
                              boolean active, Instant createdAt) {
        return createUser(username, fullName, passwordHash, active, createdAt);
    }

    public static String normalizeUsername(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}

