# Part 3 (employees and reports): integration notes

For the AI agent, or person, who merges this part into the full project.
The "Team API (binding)" section of the team plan is the authority. If this note and the Team API disagree, follow the Team API and tell the team.

## What this part is

Part 3 covers requirement 8 (employee management) and requirement 7 (sales reports that open in Notepad). Owner: TeamMember#3.

| Folder | Contents |
| --- | --- |
| `src/store/common` | `Employee`, `Role`: shared entities used by the whole team |
| `src/store/part_3_employees` | `EmployeeService`, `EmployeeModule` (`EMP_*`), `ReportService`, `ReportModule` (`REPORT_*`), `Report` and its four subclasses |
| `src/store/part_3_employees` (client menus) | `EmployeeMenu`, `ReportMenu`, `ReportViewer` |
| `data/employees.txt` | Seed data: 7 employees in branches 1, 2 and 3 |
| `src/store/part_3_employees/*Test.java` | Two test classes with a `main` (no JUnit) |

`src` does not compile alone. It needs the classes of parts 1, 2, 4 and 5 listed below. It was built and tested against stubs, and over sockets against a throwaway server written from the Team API. The files were moved to the repo's `part_3_employees` package and re-tested against the stubs with the same folder names. **It has not yet run with the other members' real code**, and opening Notepad has not been tried on Windows.

## How it fits into the system

1. A menu on the client sends one line, for example `REPORT_DAILY|1|2026-12-01`, through `ClientConnection.request` (part 1).
2. The server's `RequestRouter` (part 1) finds the handler that `ReportModule` or `EmployeeModule` registered.
3. The handler checks the user with `Permissions` (part 2) and the session's `ClientHandler` (part 1).
4. `EmployeeService` changes `employees.txt` and logs (part 5), or `ReportService` reads a copy of the sales (part 4).
5. The handler returns the reply text without `OK|`, or throws a `StoreException` that part 1 turns into `ERROR|message`.

## Rules for the merge

- Copy the files into the same packages. Do not rename classes, methods, commands or file fields.
- If a connection does not fit, fix the side that differs from the Team API. Do not add shortcuts between parts.
- If the API itself must change, stop and ask the team first.
- Do not create a second `Employee`, `Role` or `EmployeeService`. If a stub of one of them is in the project, these files replace it.
- Use only techniques from the course lectures: no streams, JUnit, database, external libraries or GUI. The one exception here is `ProcessBuilder` for Notepad, and it is marked in the code.

## Connections, part by part

### Part 1: server, client and networking

Server start-up must do these, before it accepts clients:

```java
EmployeeModule.registerAll();
ReportModule.registerAll();
EmployeeService.getInstance().load();
```

The client must add the menus:

```java
ClientMain.registerMenu(new EmployeeMenu());
ClientMain.registerMenu(new ReportMenu());
```

Watch for:

- **`isAllowed` before `run`.** Both menus remember the `admin` value passed to `isAllowed(role, admin)`. `ClientMain` must call it on the same menu object after login and before `run`. Otherwise an admin sees a regular user's options.
- **`ClientMain.getCurrentUser()`** must return an `Employee` with the correct `branchId` and `role` from the `LOGIN` reply. The menus do not read its other fields.
- **Empty replies.** `EMP_LIST` for a branch with no employees returns `OK|`. `request` must then return an empty string, not null and not an error.
- **Reports are one line.** Report lines are joined with `;`, and the menu turns them back into lines. Do not trim or split the reply: spaces and empty lines are part of the layout.
- **Exceptions.** `NotFoundException` and `InvalidInputException` need a public constructor that takes a `String`.
- **Working folder.** `data/employees.txt` is relative to the folder where the server starts. Reports are saved in `reports/` next to the client.
- **`Protocol` class.** The command words are now constants in `EmployeeModule` and `ReportModule`, and plain text in the two menus. When `Protocol` exists, move them there and keep the same values.

### Part 2: login, admin and permissions

- Login calls `EmployeeService.getInstance().findByNumber(number)`. It throws `NotFoundException` if there is no such employee, so turn that into a clear login failure.
- For every logged-in user who is not an admin, login must call `ClientHandler.setEmployee`. The handlers read the branch and role from there.
- Part 3 calls `Permissions.requireLogin`, `requireAdmin` and `requireRole(client, Role.SHIFT_MANAGER)`. `PermissionDeniedException` needs a public `String` constructor.
- `users.txt` must use employee numbers that exist in `employees.txt`: 1001, 1002, 1003, 2001, 2002, 3001, 3002.

The Team API says who may use each command. Part 3 adds these limits, which are **assumptions that part 2 still has to confirm**:

- A shift manager adds and updates only cashiers and sellers of their own branch. Only an admin may appoint or edit a shift manager.
- Users who are not admins list only the employees of their own branch.
- A shift manager gets the daily report of their own branch only. The other three reports cover the whole chain.

### Part 4: inventory and sales

- Part 3 calls `InventoryService.getSalesCopy()`, `getAllProducts()` and `getAllBranches()`. All three must return copies made under a lock, because reports loop over them while sales continue.
- Getters used: `Sale` (`getSaleId`, `getTime`, `getBranchId`, `getItems`, `getTotal`), `SaleItem` (`getProduct`, `getQuantity`, `getUnitPrice`, `getTotal`), `Product` (`getSku`, `getName`, `getCategory`), `Branch` (`getId`, `getName`).
- `SaleItem.getUnitPrice()` must be the price actually paid after the customer's deal, not the list price. Otherwise report totals are wrong.
- When sales are loaded from `sales.txt`, each `SaleItem` needs the full `Product`, because the category report uses its category.
- `branches.txt` must contain branches 1, 2 and 3. Adding or updating an employee in an unknown branch is rejected.
- **Deadlock risk.** `EmployeeService` calls `getAllBranches()` while holding its own lock. `InventoryService` must not call `EmployeeService` while holding a lock. `sell` already receives the seller as an `Employee`, so it has no need to.

### Part 5: customers and logs

- Part 3 calls `Logger.getInstance().log(LogType.EMPLOYEE, text)` after every add, update and remove, while holding the `EmployeeService` lock. `log` must return at once, never throw, and never call `EmployeeService`.
- The log text contains commas. In `time,text` files, only the first comma separates the fields.

### Part 6: chat

There is no direct call in either direction. Chat uses `Employee` and `Role` from this part. `Employee` never changes after it is created, so it is safe to share between threads. `equals` compares the ID number.

## Open points: do not decide these alone

1. **Full employee details (whole team).** `EMP_LIST` returns only number, name and role, so no screen shows an employee's ID, phone or bank account. A new command such as `EMP_GET` would solve it, but it changes the Team API.
2. **Changed or removed employees (part 2).** A logged-in user keeps the old `Employee` in the session after an update or removal, and so keeps the old role and branch until logout.
3. **Reused employee numbers (part 2).** If a removed employee's account stays in `users.txt` and the number is given to someone else, the old account opens as the new employee.
4. **Hebrew text (part 1).** In a trial server that read lines with `DataInputStream.readLine`, as in lecture 10, Hebrew names were corrupted. Use UTF-8 on both sides, or agree on English data only.
5. **Questions for the lecturer.** What "a bit of privacy for employees" means (reports show no employee numbers or customer IDs), and whether date ranges are needed (the daily report covers one day).

## Checks after the merge

With the whole project compiled into `out`, run from the project folder:

```
java -cp out store.part_3_employees.EmployeeServiceTest
java -cp out store.part_3_employees.ReportServiceTest
```

Each should print `25 passed, 0 failed`. They need branches 1 to 3 to exist. They write only to `test-data/`, which should not be committed.

Then try it with the real server and at least two clients:

1. As an admin, add an employee. From a second client in that branch, list employees and see the new one.
2. As a cashier, check that Reports is hidden and that sending `REPORT_BRANCH` directly returns `ERROR`.
3. As a shift manager, check that editing an employee of another branch is refused.
4. Make a sale to a VIP customer, then check that all four reports show the price paid.
5. On Windows, open each of the four reports in Notepad.
6. Restart the server and check that the added employee is still there.
