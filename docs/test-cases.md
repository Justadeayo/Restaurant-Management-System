# Test cases

These are the 19 test cases from Section 11.2 of the project document. Each one is either automated or run by hand.

| ID | Case | Type | How it is checked |
|---|---|---|---|
| TC-01 | Log in with correct details | Integration | `TestCasesDbTest.tc01` |
| TC-02 | Log in with a wrong password | Integration | `TestCasesDbTest.tc02` |
| TC-03 | Log in to an inactive account with the right password | Integration | `TestCasesDbTest.tc03` |
| TC-04 | Cashier looks for manager screens | System (manual) | Script below |
| TC-05 | Add an item with a negative price | System (manual) | Script below. The desktop screen relies on the database check; the web screen checks first. |
| TC-06 | Add an item whose name already exists | Integration | `TestCasesDbTest.tc06` |
| TC-07 | Enter a quantity of 0, -2 or 1.5 | Unit (0 and -2), manual (1.5) | `TestCasesUnitTest.tc07`; script below for 1.5 |
| TC-08 | Order a quantity greater than the stock | Integration | `TestCasesDbTest.tc08` |
| TC-09 | Pay a confirmed table order by cash | Integration | `TestCasesDbTest.tc09` |
| TC-10 | Pay the same order a second time | Integration | `TestCasesDbTest.tc10` |
| TC-11 | Payment fails after the payment row is written | Manual (fault injection) | Script below |
| TC-12 | Database stops during order confirmation | Manual (fault injection) | Script below |
| TC-13 | Change a menu price after an order is paid | Integration | `TestCasesDbTest.tc13` |
| TC-14 | Deactivated item on the New Order screen | System (manual) | Script below |
| TC-15 | Stock adjustment that would make stock negative | Integration | `TestCasesDbTest.tc15` |
| TC-16 | Direct SQL attempt to set negative stock or price | Integration | `TestCasesDbTest.tc16` |
| TC-17 | Report with a start date after the end date | System (manual) | Script below |
| TC-18 | Sales report over known orders, including one cancelled order | System (manual) | Script below |
| TC-19 | Cancel an order after it has been paid | Unit and integration | `TestCasesUnitTest.tc19`, `TestCasesDbTest.tc19` |

## Running the automated cases

1. Create an empty MySQL database and apply `database_schema.sql`, then the migrations in order (`003`, `004`, `005`).
2. Export the connection details and run the tests:

```
export RMS_TEST_DB_URL="jdbc:mysql://localhost:3306/rms_test"
export RMS_TEST_DB_USER="rms"
export RMS_TEST_DB_PASSWORD="..."
gradle test
```

Without `RMS_TEST_DB_URL`, the database cases are skipped and only the unit cases run.

## Manual cases

Record the result and the date in the Result column. Use PASS or FAIL, and note anything unexpected.

| ID | Steps | Expected | Result |
|---|---|---|---|
| TC-04 | Log in as a cashier. Look through every menu and try to open the manager screens. | No manager screens are shown. | |
| TC-05 | Manager: open Add Menu Item, enter a price of -100, save. | Rejected with a message. Nothing is saved (check the menu list). | |
| TC-07 | Cashier: in the quantity field, type 1.5, then save. | Rejected. Whole numbers only. | |
| TC-11 | Put a payment through while the `payments` insert is forced to fail (for example, a trigger that raises an error on insert, on a test database only). | No payment row, stock unchanged, order status unchanged. | |
| TC-12 | Start confirming a new order, then stop MySQL before confirming. | An error is shown. No order is saved. No success message appears. | |
| TC-14 | Manager: deactivate an item. Cashier: open New Order. | The item is not selectable. | |
| TC-17 | Manager: Sales Reports, set the start date later than the end date, generate. | Refused with an explanation. | |
| TC-18 | Create three paid orders on known dates with known items and methods, and one cancelled order. Work out the totals by hand. Generate the report for those dates. | Day, method and item figures and the grand total match the hand calculation. The cancelled order is excluded. | |
