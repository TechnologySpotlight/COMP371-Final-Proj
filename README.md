# UFV IT Ticketing System

A command-line IT help-desk application for UFV, written in **Java 21**, built with **Maven**, using **MongoDB** as a database.

Git Repository URL: https://github.com/TechnologySpotlight/COMP371-Final-Proj

Demo Video URL: https://www.youtube.com/watch?v=l5Pdmqc2t2g

## Roles
**Student** can register themselves,  create tickets, update their own tickets, comment and view their own tickets.
**Support Staff** can view all tickets (filter by status), update any ticket, change status, comment and **close** tickets (resolution required).
**Administrator** can create user accounts of any role, list users, **deactivate** users and **reactivate** users.

There is a default administrator account set up: username `admin`, password `ChangeMe123`. Users are advised to log in, create their own admin and support accounts, then deactivate the default one.

## User-facing features
1. Account registration and login (passwords hashed with salted PBKDF2)
2. Create tickets (title, description, priority)
3. Update tickets (students: own tickets; support: any ticket) and change status
4. Close tickets with a resolution note (support staff)
5. Admin user management: add, list, deactivate, reactivate
6. Comments and ticket detail view; role-filtered ticket lists

## Design patterns
**Repository** uses `Repository`, `UserRepository`, `TicketRepository`, Mongo + in-memory implementations. Services never touch MongoDB directly and tests run without a database.

**Factory** a Factory Method with `UserFactory` as the creator, `StudentFactory`, `SupportStaffFactory` and `AdministratorFactory` as the concrete creators as well as `UserFactoryRegistry` as the selector.  This is a single place that maps a `Role` to `Student` / `SupportStaff` / `Administrator`, while validating input and hashing passwords.

**Observer** uses `TicketEventPublisher`, `NotificationListener`, `AuditLogListener`.  `TicketService` publishes events, console notifications and the `audit.log` file react without the service knowing about them.

## Prerequisites
* JDK 21+
* Maven 3.8+
* MongoDB Atlas

## Build, test, run
The officially supported method is to run it in an IDE such as Eclipse.  Import the project (File -> Open projects from file system), then expand the src/main/java folder and the comp371.finalproject package.  Run Main.java to run the application.

This application utilizes MongoDB Atlas, and as such, a connection string is required to connect the application to the cloud-based database.  To connect the connection string in Eclipse, right click on Main.java, Run As -> Run Configurations.  In the run configurations menu, click on te Environment tab, then click on the "Add" button.  In the New Environment Variable add menu, the Name is "MONGODB_URI", and the Value is the connection string which is provided in the comments on the Brightspace submission.  Click OK, and the connection string is now added.

**PLEASE NOTE** This connection string only allows the application to add/remove/change values within the database and does not give direct access to the database.


## Automated tests
This program has four different automated tests.  Tests use in-memory repositories, so they exercise real business logic with no database.  Each uses JUnit for testing, so all that is required to run each of the automated tests in an IDE is to right click on the test -> Run As -> JUnit Test.

`TicketServiceTest verifies ticket lifecycle and permissions. It ensures students can only create and update their own tickets, support staff closes the ticket with a resolution and closed tickets are read-only.

`UserAccountTest` verifies that admin can add, deactivate and reactivates users, duplicate users are rejected, deactivated users cannot log in and admin cannot deactivate themselves.

`UserFactoryTest` verifies that Factory returns the right subclass and permissions as well as hashes passwords and validates input.

`TicketEventObserverTest` verifies that observers receive events, failing listeners are isolated, unsubscribe works and notifications reach the correct ticket owner.

## Project layout
```
src/main/java/com/university/ticketing/
  Main.java                 composition root (MongoDB + wiring)
  cli/ConsoleApp.java       menus and input handling
  model/                    User (Student, SupportStaff, Administrator), Ticket, enums
  factory/UserFactory.java  Factory pattern
  repository/               Repository pattern (mongo/ and memory/)
  observer/                 Observer pattern
  service/                  AuthService, UserService, TicketService (business rules)
  security/PasswordHasher   PBKDF2 hashing
  exception/                domain exceptions
```

## MongoDB data
* `users` collection: `_id` = username, `fullName`, `passwordHash`, `role`, `active`, `createdAt`
* `tickets` collection: `_id` = ticket id (e.g. `TKT-1A2B3C4D`), `title`, `description`, `priority`, `status`, `createdBy`, `assignedTo`, `resolution`, `createdAt`, `updatedAt`, embedded `comments[]`
