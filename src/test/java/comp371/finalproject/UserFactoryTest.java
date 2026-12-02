package comp371.finalproject;

import comp371.finalproject.Administrator;
import comp371.finalproject.PasswordHasher;
import comp371.finalproject.Permission;
import comp371.finalproject.Role;
import comp371.finalproject.Student;
import comp371.finalproject.SupportStaff;
import comp371.finalproject.User;
import comp371.finalproject.UserFactory;
import comp371.finalproject.ValidationException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class UserFactoryTest {

    private static User create(Role role, String username, String fullName, String password) {
        return UserFactoryRegistry.forRole(role).create(username, fullName, password);
    }

    @Test
    void registryReturnsTheConcreteCreatorForEachRole() {
        assertInstanceOf(StudentFactory.class, UserFactoryRegistry.forRole(Role.STUDENT));
        assertInstanceOf(SupportStaffFactory.class, UserFactoryRegistry.forRole(Role.SUPPORT_STAFF));
        assertInstanceOf(AdministratorFactory.class, UserFactoryRegistry.forRole(Role.ADMINISTRATOR));
        assertThrows(ValidationException.class, () -> UserFactoryRegistry.forRole(null));
    }

    @Test
    void eachConcreteCreatorProducesItsOwnUserSubclass() {
        assertInstanceOf(Student.class, create(Role.STUDENT, "stu1", "Stu", "password123"));
        assertInstanceOf(Administrator.class, create(Role.ADMINISTRATOR, "adm1", "Adm", "password123"));
        assertInstanceOf(SupportStaff.class, create(Role.SUPPORT_STAFF, "sup1", "Sup", "password123"));
    }

    @Test
    void rolesHaveTheExpectedPermissions() {
        User student = create(Role.STUDENT, "stu1", "Stu", "password123");
        User admin = create(Role.ADMINISTRATOR, "adm1", "Adm", "password123");
        User support = create(Role.SUPPORT_STAFF, "sup1", "Sup", "password123");

        assertTrue(student.hasPermission(Permission.CREATE_TICKET));
        assertFalse(student.hasPermission(Permission.CLOSE_TICKET));
        assertTrue(admin.hasPermission(Permission.MANAGE_USERS));
        assertFalse(admin.hasPermission(Permission.CREATE_TICKET));
        assertTrue(support.hasPermission(Permission.CLOSE_TICKET));
        assertFalse(support.hasPermission(Permission.MANAGE_USERS));
    }

    @Test
    void passwordIsHashedAndVerifiable() {
        User user = create(Role.STUDENT, "stu1", "Stu", "password123");
        assertNotEquals("password123", user.getPasswordHash());
        assertTrue(PasswordHasher.verify("password123", user.getPasswordHash()));
        assertFalse(PasswordHasher.verify("wrong-password", user.getPasswordHash()));
    }

    @Test
    void usernameIsNormalisedAndInvalidInputRejected() {
        assertEquals("alice", create(Role.STUDENT, "  Alice ", "Alice", "password123").getUsername());
        assertThrows(ValidationException.class, () -> create(Role.STUDENT, "a b", "X", "password123"));
        assertThrows(ValidationException.class, () -> create(Role.STUDENT, "alice", "X", "short"));
        assertThrows(ValidationException.class, () -> create(Role.STUDENT, "alice", " ", "password123"));
    }

    @Test
    void restoreKeepsStoredValuesWithoutValidationOrRehashing() {
        Instant created = Instant.parse("2026-01-15T10:00:00Z");
        User restored = UserFactoryRegistry.forRole(Role.SUPPORT_STAFF)
                .restore("sam", "Sam Support", "stored-hash", false, created);
        assertInstanceOf(SupportStaff.class, restored);
        assertEquals("stored-hash", restored.getPasswordHash());
        assertFalse(restored.isActive());
        assertEquals(created, restored.getCreatedAt());
    }

    @Test
    void normalizeUsernameIsSharedByLoginAndCreation() {
        assertEquals("bob", UserFactory.normalizeUsername("  BoB "));
    }
}
