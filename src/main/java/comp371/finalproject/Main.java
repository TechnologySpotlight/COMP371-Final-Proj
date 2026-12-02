package comp371.finalproject;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import org.bson.Document;

import java.nio.file.Path;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        String uri = System.getenv("MONGODB_URI");
        if (uri == null || uri.isEmpty()) {
            System.err.println("MONGODB_URI is not set. Configure it before running this demo.");
            return;
        }
        String dbName = env("MONGODB_DATABASE", "comp371_finalproject");

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(uri))
                .applyToClusterSettings(b -> b.serverSelectionTimeout(5, TimeUnit.SECONDS))
                .build();

        try (MongoClient client = MongoClients.create(settings)) {
            MongoDatabase db = client.getDatabase(dbName);
            try {
                db.runCommand(new Document("ping", 1));
            } catch (MongoException e) {
                System.err.println("Could not connect to MongoDB Atlas: " + e.getMessage());
                System.err.println("Check the connection string, the database user's password, and that your IP is in Atlas > Network Access.");
                return;
            }

            UserRepository userRepo = new MongoUserRepository(db);
            TicketRepository ticketRepo = new MongoTicketRepository(db);

            TicketEventPublisher publisher = new TicketEventPublisher();
            publisher.subscribe(new NotificationListener(System.out));
            publisher.subscribe(new AuditLogListener(Path.of("audit.log")));

            UserService userService = new UserService(userRepo);
            AuthService authService = new AuthService(userRepo);
            TicketService ticketService = new TicketService(ticketRepo, publisher);

            if (userService.ensureDefaultAdmin()) {
                System.out.println("First run: created default administrator '" + UserService.DEFAULT_ADMIN_USERNAME
                        + "' with password '" + UserService.DEFAULT_ADMIN_PASSWORD + "'. Please create your own admin and deactivate this one.");
            }

            new ConsoleApp(new Scanner(System.in), System.out, authService, userService, ticketService).run();
        }
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}

