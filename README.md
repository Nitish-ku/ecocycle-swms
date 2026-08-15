# EcoCycle: Smart Waste Management System

A desktop app built with **Java Swing + JDBC + MySQL**, per the NSP toolset
(Oracle JDK 21, IntelliJ IDEA Community, MySQL Workbench, MySQL Connector).

Citizens can register, request a waste pickup, and report bin issues.
Admin manages bins, trucks, assigns pickups to trucks, and resolves
complaints.

## 1. Prerequisites

- **Oracle JDK 21** — https://www.oracle.com/in/java/technologies/downloads/#java21
- **MySQL Server 8.0** + **MySQL Workbench**
- **IntelliJ IDEA Community Edition**
- Internet access the first time you open the project in IntelliJ, so Maven
  can download the `mysql-connector-j` dependency listed in `pom.xml`.

## 2. Set up the database

1. Open MySQL Workbench, connect to your local MySQL server.
2. Open `db/schema.sql` from this project (File → Open SQL Script) and run it
   (the lightning-bolt icon). This creates the `ecocycle_db` database, all 5
   tables, and seeds a default admin account plus a couple of sample bins
   and trucks.

## 3. Configure the connection

Copy `src/main/resources/db.properties.example` to
`src/main/resources/db.properties` (same folder) and fill in your own MySQL
username/password:

```
db.url=jdbc:mysql://localhost:3306/ecocycle_db?useSSL=false&serverTimezone=UTC
db.user=root
db.password=your_mysql_password_here
```

`db.properties` is git-ignored on purpose — it holds a real password and
should never be committed. Only `db.properties.example` (with placeholder
values) is tracked in git.

## 4. Open and run in IntelliJ IDEA

1. **File → Open** → select the `ecocycle` folder (this one). IntelliJ will
   detect `pom.xml` and import it as a Maven project automatically.
2. **File → Project Structure → SDK** → set it to your Oracle JDK 21
   installation if it isn't picked up automatically.
3. Wait for Maven to finish downloading `mysql-connector-j` (bottom status
   bar).
4. Open `src/main/java/com/ecocycle/Main.java` and click the green **Run**
   arrow next to `public static void main`.

## 5. Default logins

| Role    | Email                | Password  |
|---------|-----------------------|-----------|
| Admin   | admin@ecocycle.com    | admin123  |
| Citizen | *(register your own via the "Create an account" link on the login screen)* |

## 6. Project structure

```
ecocycle/
├── pom.xml                     # Maven build file (JDK 21, mysql-connector-j)
├── db/schema.sql                # MySQL schema + seed data (run in Workbench)
├── src/main/resources/
│   └── db.properties             # DB connection settings
└── src/main/java/com/ecocycle/
    ├── Main.java                 # entry point
    ├── model/                    # plain data classes (User, Bin, Truck, ...)
    ├── dao/                      # JDBC data-access classes (one per table)
    ├── db/DBConnection.java      # JDBC connection factory
    ├── util/                     # PasswordUtil (SHA-256), Session
    └── ui/                       # all Swing screens
```

## 7. Building a standalone JAR (optional)

```
mvn clean package
java -jar target/ecocycle.jar
```

This bundles the MySQL driver into a single runnable JAR
(`target/ecocycle.jar`) via the Maven Shade plugin.

## 8. Notes for the SRS / viva

- Architecture: 3-tier — Swing UI → DAO/business logic → MySQL via JDBC.
- Passwords are stored as SHA-256 hashes, never plain text.
- All queries use `PreparedStatement` (no string-concatenated SQL, no SQL
  injection risk).
- Truck assignment (`PickupRequestDAO.assignTruck`) and pickup completion
  (`markCollected`) run inside a JDBC transaction so the `pickup_requests`
  and `trucks` tables never go out of sync.
