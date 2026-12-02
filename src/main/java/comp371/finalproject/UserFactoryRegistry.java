package comp371.finalproject;

import java.util.EnumMap;
import java.util.Map;

public final class UserFactoryRegistry {
    private static final Map<Role, UserFactory> FACTORIES = new EnumMap<>(Role.class);

    static {
        register(new StudentFactory());
        register(new SupportStaffFactory());
        register(new AdministratorFactory());
    }

    private UserFactoryRegistry() { }

    private static void register(UserFactory factory) {
        FACTORIES.put(factory.getRole(), factory);
    }

    public static UserFactory forRole(Role role) {
        if (role == null) {
            throw new ValidationException("A role is required.");
        }
        UserFactory factory = FACTORIES.get(role);
        if (factory == null) {
            throw new IllegalStateException("No factory registered for role " + role);
        }
        return factory;
    }
}
