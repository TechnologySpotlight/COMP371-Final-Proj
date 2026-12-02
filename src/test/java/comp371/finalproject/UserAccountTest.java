package comp371.finalproject;

import comp371.finalproject.AuthService;
import comp371.finalproject.AuthorizationException;
import comp371.finalproject.InMemoryUserRepository;
import comp371.finalproject.NotFoundException;
import comp371.finalproject.Role;
import comp371.finalproject.User;
import comp371.finalproject.UserService;
import comp371.finalproject.ValidationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserAccountTest {
    private UserService userService;
    private AuthService authService;
    private User admin;

    @BeforeEach
    void setUp() {
        InMemoryUserRepository repo = new InMemoryUserRepository();
        userService = new UserService(repo);
        authService = new AuthService(repo);
        userService.ensureDefaultAdmin();
        admin = authService.login(UserService.DEFAULT_ADMIN_USERNAME, UserService.DEFAULT_ADMIN_PASSWORD);
    }

    @Test
    void defaultAdminIsOnlySeededOnEmptyDatabase() {
        assertFalse(userService.ensureDefaultAdmin());
        assertEquals(1, userService.listUsers(admin).size());
    }

    @Test
    void adminCanCreateAccountsOfEveryRole() {
        userService.createUser(admin, Role.SUPPORT_STAFF, "sam", "Sam Support", "password123");
        userService.createUser(admin, Role.STUDENT, "stu", "Stu Dent", "password123");
        assertEquals(Role.SUPPORT_STAFF, authService.login("sam", "password123").getRole());
        assertEquals(Role.STUDENT, authService.login("stu", "password123").getRole());
    }

    @Test
    void nonAdminCannotCreateOrDeactivateUsers() {
        User student = userService.registerStudent("stu", "Stu Dent", "password123");
        assertThrows(AuthorizationException.class,
                () -> userService.createUser(student, Role.ADMINISTRATOR, "evil", "Evil", "password123"));
        assertThrows(AuthorizationException.class, () -> userService.deactivateUser(student, "admin"));
    }

    @Test
    void duplicateUsernameIsRejectedCaseInsensitively() {
        userService.registerStudent("stu", "Stu Dent", "password123");
        assertThrows(ValidationException.class, () -> userService.registerStudent("STU", "Other", "password123"));
    }

    @Test
    void deactivatedUserCannotLogInUntilReactivated() {
        userService.registerStudent("stu", "Stu Dent", "password123");
        userService.deactivateUser(admin, "stu");
        assertThrows(AuthorizationException.class, () -> authService.login("stu", "password123"));
        userService.reactivateUser(admin, "stu");
        assertEquals("stu", authService.login("stu", "password123").getUsername());
    }

    @Test
    void adminCannotDeactivateSelfAndUnknownUserIsReported() {
        assertThrows(ValidationException.class, () -> userService.deactivateUser(admin, "admin"));
        assertThrows(NotFoundException.class, () -> userService.deactivateUser(admin, "ghost"));
    }

    @Test
    void wrongPasswordIsRejected() {
        assertThrows(ValidationException.class, () -> authService.login("admin", "nope-nope"));
    }
}
