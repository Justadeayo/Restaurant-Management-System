# Submission notes

Group 4, SEN 311, Federal University of Agriculture, Abeokuta

Repository: https://github.com/justadeayo/restaurant-management-system

## What is submitted

The Restaurant Management System (RMS) is a desktop application for restaurant staff, built with Java 21, Swing, JDBC and MySQL. It is developed and run in NetBeans as a Gradle project.

The submitted interface is the desktop application. A web module (Spring Boot with Thymeleaf) is included for testing. It shares the same services and database, but the features added in the final release are on the desktop only.

The submission document is `docs/RMS_Project_Documentation.docx`. The project plan is `docs/RMS_Project_Plan.docx`. The two describe the same release.

## Scope

Delivered on the desktop:

- Staff login, with five roles: Manager, Cashier, Kitchen, Rider and Customer
- Menu management, with duplicate names refused
- Table and delivery orders, with a kitchen step and a rider step
- Cancelling an unpaid order with a reason
- Simulated payment by cash, card or transfer, with one successful payment per order
- Stock per item, low-stock flags, and stock reduced once at payment
- Every stock change written to the audit table
- Manager cancellation of a paid order, which restores its stock
- A Tables screen showing free, occupied and waiting-for-payment tables
- Sales reports by day, by payment method and by item, exportable to CSV

Excluded from this release: real payment processing, ingredient-level stock, suppliers, payroll, multiple branches, SMS and email notifications, and any cloud or public hosting.

## Hosting

The database runs on a local server on the restaurant's own network. No cloud service is used, because none is available to the team. Desktop clients on the same network connect to that server.

## Running the project

1. Install JDK 21, MySQL 8 or MariaDB 10.6 or newer, and NetBeans with Gradle support.
2. Create the database: `mysql -u root -p < database_schema.sql`. For an older database, run the files in `migrations/` in order, from 001 to 007.
3. Copy `.env.example` to `.env` and set the database details.
4. In NetBeans, open the project root, then right-click the `app` module and choose Run. From the command line: `./gradlew :app:run`.

The steps are in the README.

## Testing

The 19 test cases are listed in Section 11.2 of the submission document and in `docs/test-cases.md`.

- 12 are automated and run with `./gradlew test`. Database tests need the `RMS_TEST_DB_URL`, `RMS_TEST_DB_USER` and `RMS_TEST_DB_PASSWORD` variables set; they are skipped without them. The steps are in `docs/TESTING.md`.
- 7 are manual checks: TC-04, TC-05, TC-11, TC-12, TC-14, TC-17 and TC-18. Each is recorded as PASS or FAIL in the test log.

## Known limits

- Paid-order cancellation restores stock and marks the payment cancelled. No money is returned, because payments are simulated.
- Two cashiers selling the last item at the same moment is handled by a conditional stock update, but this has not been load-tested.
- The web module does not include paid-order cancellation, the Tables screen, or the CSV export.

## Group

Adekunle Justus (leader), Ajao Oladamola, Inwuna Goodluck, Ogunlana Olusegun, Okwe Emmanuel, Olaore Joseph, Omodunbi Hephzibah, Raimi Obed, Yakubu Ismail.

Roles are in Section 17 of the submission document.