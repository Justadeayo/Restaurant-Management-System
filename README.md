# Restaurant Management System (RMS)

RMS is a desktop application for running a restaurant's daily work: taking orders, recording payments, tracking stock, managing tables, and reporting on sales. It is built with Java Swing, JDBC, MySQL, and Gradle, and is developed and submitted in NetBeans.

Repository: https://github.com/justadeayo/restaurant-management-system

There are several staff accounts:

- **Manager:** manages the menu, stock, staff accounts, tables, and sales reports. Managers can also cancel a paid order, which puts its stock back.
- **Cashier:** takes orders, shows the tables, and records payments. Cashiers can cancel an unpaid order with a reason.
- **Kitchen** and **Rider:** see the orders that are theirs to work on.

The desktop application is the main interface. The web module is a secondary interface kept for testing, described at the end of this file.

Payments are simulated (cash, card, or transfer), and stock is deducted automatically when a payment succeeds. Every stock change, including sales, manual adjustments and cancellations, is written to the `inventory_movements` audit table. Menu items are deactivated rather than deleted, so order history stays intact.

Reports can be exported to a CSV file from the Reports screen.

---

## Setup

### Requirements

- JDK 21 (Gradle downloads it automatically if it is missing)
- MySQL Server 8 or newer, or MariaDB 10.6 or newer, running on the restaurant's local network
- NetBeans with Gradle support (the project opens as a Gradle project)
- Git

### 1. Create the database

Start the MySQL server, then run the schema from the project root:

```
mysql -u root -p < database_schema.sql
```

This creates the `restaurant_management` database, its tables, and a default manager account. A new database needs only this file; the migrations below are for upgrading an existing one.

If you already have an older database, upgrade it rather than recreating it. Run the migrations in order, from `001` to `007`, skipping any your database already has:

```
mysql -u root -p < migrations/001_add_roles.sql
mysql -u root -p < migrations/002_order_flow.sql
mysql -u root -p < migrations/003_customer_orders.sql
mysql -u root -p < migrations/004_completed_status.sql
mysql -u root -p < migrations/005_cancel_unpaid_orders.sql
mysql -u root -p < migrations/006_repair_legacy_orders.sql
mysql -u root -p < migrations/007_dining_tables.sql
```

Each migration file begins with `USE restaurant_management;`, so the database name does not need to be given on the command line.

### 2. Configure the database connection

Copy `.env.example` to `.env` in the project root, then set your MySQL details:

```
DB_URL=jdbc:mysql://localhost:3306/restaurant_management
DB_USER=root
DB_PASSWORD=your_mysql_password
```

`.env` is listed in `.gitignore`, so your password is never committed. Exporting a real environment variable with the same name overrides the value in the file, which is useful in CI. The file is found from the project root or the `app` folder; set `RMS_ENV_FILE` to an absolute path if you keep it somewhere else.

### 3. Open and run in NetBeans (recommended)

1. In NetBeans choose **File > Open Project** and select the project's root folder (the one with `settings.gradle`).
2. Let NetBeans finish loading the Gradle project. It downloads the dependencies the first time.
3. Right-click the **app** module and choose **Run**.

### 3b. Build and run from the command line

macOS and Linux:

```
./gradlew run
```

Windows:

```
gradlew.bat run
```

To build and run the automated tests without starting the application:

```
./gradlew build
./gradlew test
```

Database-backed tests need a separate test database. See `docs/TESTING.md`.

## Web version (for testing)

The `web` module runs the same database and business logic in a browser. It is kept as a secondary interface for testing; the submitted scope is the desktop application. Features added after the web module was first built (paid-order cancellation, stock audit, tables screen, CSV export) are on the desktop only.

Run it from the project root, after completing the setup above:

```
./gradlew :web:bootRun
```

Open `http://<your-PC-IP>:8080` on your phone, or `http://localhost:8080` on the PC, and log in with the same accounts. Prices are read from the database on the server, never from the page.
