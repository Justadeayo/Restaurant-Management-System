# Testing the Restaurant Management System

This guide explains how to run the automated tests and the manual test cases. It covers Linux, macOS, Termux and Windows.

## What you need

- JDK 21 (Gradle downloads it if missing)
- MySQL 8 or newer, or MariaDB
- Git, and this project cloned

## 1. Create a separate test database

Use a test database so the tests never touch the real `restaurant_management` data.

Every SQL file in this project starts with `USE restaurant_management;`. To load a file into a different database, replace that name first.

A fresh database needs only `database_schema.sql`. It already includes everything the migrations add, so do not run the migrations on a fresh database. Running them after the schema causes "duplicate column" errors.

**Linux, macOS and Termux:**

```
mysql -u root -p -e "CREATE DATABASE rms_test;"
sed 's/restaurant_management/rms_test/g' database_schema.sql | mysql -u root -p
```

**Windows (PowerShell):**

```
mysql -u root -p -e "CREATE DATABASE rms_test;"
(Get-Content database_schema.sql) -replace 'restaurant_management', 'rms_test' | mysql -u root -p
```

The schema also creates a default manager account. The tests do not use it.

## 2. Point the tests at the test database

Set three variables in the same terminal you run Gradle from.

**Linux, macOS and Termux:**

```
export RMS_TEST_DB_URL="jdbc:mysql://localhost:3306/rms_test"
export RMS_TEST_DB_USER="root"
export RMS_TEST_DB_PASSWORD="your_mysql_password"
```

**Windows PowerShell:**

```
$env:RMS_TEST_DB_URL="jdbc:mysql://localhost:3306/rms_test"
$env:RMS_TEST_DB_USER="root"
$env:RMS_TEST_DB_PASSWORD="your_mysql_password"
```

**Windows Command Prompt:** use `set RMS_TEST_DB_URL=...` in place of `$env:`.

Never point these variables at `restaurant_management`.

## 3. Run the automated tests

```
./gradlew test          (Linux, macOS, Termux)
.\gradlew.bat test      (Windows)
```

- Without the variables, the unit cases run and the database cases are skipped.
- With the variables, 12 cases run automatically: the 11 database cases, plus TC-07 for zero and negative quantities. The database cases create their own users and menu items with random names, so you can run them again without resetting the database.

The results are in `app/build/reports/tests/test/index.html`. Open it in a browser to see each test.

## 4. Run the manual cases

Seven cases are checked by hand: TC-04, TC-05, TC-11, TC-12, TC-14, TC-17 and TC-18. TC-07 also has a manual check for the decimal input (1.5). The steps and expected results are in `docs/test-cases.md`. Record PASS or FAIL against each one.

TC-11 needs a trigger that makes inserts into `payments` fail. Add it only to `rms_test`, and remove it afterwards.

## Troubleshooting

| Problem | Fix |
|---|---|
| Database cases show as skipped | The variables are not set in this terminal. Set them again and run Gradle from the same window. |
| `Access denied` | Check `RMS_TEST_DB_USER` and `RMS_TEST_DB_PASSWORD`. |
| `Unknown database 'rms_test'` | Run the `CREATE DATABASE` step again. |
| `Database credentials missing` | Copy `.env.example` to `.env` in the project root and set `DB_URL`, `DB_USER` and `DB_PASSWORD`. |
| Tests fail after a previous run | Drop and recreate `rms_test` to start clean, then repeat step 1. |
| Upgrading an older database | If `orders` still has `cashier_id`, run migrations 003, 004 and 005 in order against `restaurant_management`. If `orders` has `customer_name` and no `cashier_id`, it is from a much older schema: run `migrations/006_repair_legacy_orders.sql` once instead. |
