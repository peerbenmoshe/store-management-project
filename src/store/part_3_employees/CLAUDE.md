# Part 3: Employees and reports (owner: Adi), package `store.part_3_employees`

Completes requirements 8 (employee management) and 7 (reports: by branch, by product, by
category, daily; opened in Notepad).

## What this part owns (Team API, binding)

- `Employee` and `Role` (in `store.common`), `EmployeeService` (Singleton, Persistable),
  `ReportService`, `EmployeeModule.registerAll()`, `ReportModule.registerAll()`.
- Commands EMP_ADD, EMP_UPDATE, EMP_REMOVE, EMP_LIST, REPORT_BRANCH, REPORT_PRODUCTS,
  REPORT_CATEGORIES, REPORT_DAILY. File `employees.txt`.
- Part 2 calls `EmployeeService.findByNumber`. Keep all listed signatures exactly.

## What this part uses (call only these)

- Part 4 (Eliran): `InventoryService.getSalesCopy`, `getAllProducts`, `getAllBranches`.
  Always report from `getSalesCopy()`, never from a live list.
- Part 2 (Moshe): `Permissions`. Part 5 (Tomer): `Logger.log(LogType.EMPLOYEE, text)`.
- Part 1 (Yuri): plumbing.

Work alone against their stubs (start reports from Part 4's fake sales).

## Lectures to study first

06 Inheritance (Employee example, LocalDate), 05 Collections (Map), 01 Simple
(StringBuilder), 04 Files (PrintWriter), 08 Design patterns (Template).

## Build order

1. `Employee` with every spec field. Role enum is enough unless roles need different
   behavior (then subclasses like lecture 06's Employee hierarchy; that needs team OK
   since `Employee` is in the Team API).
2. `EmployeeService`: add, update, remove, list by branch, find by number, in a `Vector`,
   saved to `employees.txt`. Validate: ID 9 digits, phone 10 digits. Test with a `main`.
3. Employee client menu (admin and shift managers, per the command table).
4. Reports with the Template pattern: abstract `Report` with a fixed `generate()` calling
   `header()`, `body()`, `footer()`; one subclass per report type.
5. Build text with `StringBuilder`, sum with `HashMap` (e.g. per category). Over the wire
   the report is one field with lines joined by `;`.
6. The client writes the report to a `.txt` with `PrintWriter` and opens it in Notepad.
   `new ProcessBuilder("notepad.exe", path).start()` is NOT from the lectures and works on
   Windows only: mark it with `// NOT FROM LECTURES:` and be ready to explain it.

## Open questions for the lecturer

"Sales statistics with a bit of privacy for employees": what to hide, from whom? Notepad
from code OK? Daily reports only, or date ranges?

## Done when

An employee added on one client is visible from another, and each of the 4 reports opens in
Notepad with correct numbers from the seed data.
