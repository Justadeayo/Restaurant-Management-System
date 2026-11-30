# Restaurant Management System (RMS)

RMS is a desktop application for running a restaurant's daily work: taking orders, recording payments, tracking stock, and reporting on sales. It is built with Java Swing, JDBC, MySQL, and Gradle.

There are two kinds of staff accounts:

- **Manager:** manages the menu, stock, staff accounts, and sales reports.
- **Cashier:** takes orders and records payments.

Payments are simulated (cash, card, or transfer), and stock is deducted automatically when a payment succeeds. Menu items are deactivated rather than deleted, so order history stays intact.

---

## Setup

### Requirements

- JDK 21 (Gradle downloads it automatically if it is missing)
- MySQL Server 8 or newer
- Git

### 1. Create the database

Start the MySQL server, then run the schema from the project root:

```
mysql -u root -p < database_schema.sql
```

This creates the `restaurant_management` database, its tables, and a default manager account.

If you already have an older database whose `orders` table has a `customer_name` column instead of `cashier_id`, upgrade it rather than recreating it:

```
mysql -u root -p < migrations/006_repair_legacy_orders.sql
```

### 2. Configure the database connection

Copy `.env.example` to `.env` in the project root, then set your MySQL details:

```
DB_URL=jdbc:mysql://localhost:3306/restaurant_management
DB_USER=root
DB_PASSWORD=your_mysql_password
```

`.env` is listed in `.gitignore`, so your password is never committed. Exporting a real environment variable with the same name overrides the value in the file, which is useful in CI. The file is found from the project root or the `app` folder; set `RMS_ENV_FILE` to an absolute path if you keep it somewhere else.

### 3. Build and run

macOS and Linux:

```
./gradlew run
```

Windows:

```
gradlew.bat run
```

To build without running:

```
./gradlew build
```

## Web version

The `web` module runs the same database and business logic in a browser, so it can be opened on a phone on the same Wi-Fi.

Run it from the project root, after completing the setup above:

```
./gradlew :web:bootRun
```

Open `http://<your-PC-IP>:8080` on your phone, or `http://localhost:8080` on the PC, and log in with the same accounts. Prices are read from the database on the server, never from the page.
