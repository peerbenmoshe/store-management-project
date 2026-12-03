# Part 2: Login, admin and permissions (owner: Moshe), package `store.part_2_auth`

Completes requirements 2 (login), 3 (admin screen and password policy), 4 (branch-scoped
view) and 9.g (no double connection from two computers). Decides who you are and what you
may see.

## What this part owns (Team API, binding)

- `UserAccount` (in `store.common`), `SessionManager` (Singleton), `Permissions`,
  `LoginFailedException`, `PermissionDeniedException`, `AuthModule.registerAll()`.
- Commands LOGIN, LOGOUT, USER_ADD, POLICY_SET. Files `users.txt`, `policy.txt`.
- Other parts call `SessionManager.isOnline`, `getOnlineInBranch`, `getHandler` and the
  three `Permissions.require*` methods. Keep those signatures exactly.

## What this part uses (call only these)

- Part 3 (Adi): `EmployeeService.findByNumber`.
- Part 6 (Pe'er): `ChatMediator.userOnline(e)` right after login, `userOffline(e)` right
  before logout or disconnect.
- Part 5 (Tomer): `Logger.log(LogType.LOGIN, text)`.
- Part 1 (Yuri): plumbing, `ClientHandler.setEmployee` / `setAdmin`.

Work alone against their stubs.

## Lectures to study first

01 Simple (String methods), 03 Exceptions, 05 Collections (Map), 09 Threads
(synchronized), 08 Design patterns (Singleton, Proxy).

## Build order

1. `UserAccount` with `save(PrintWriter)` and a `Scanner` constructor.
2. `PasswordPolicy`: min length, needs digit, needs letter. Check with a `charAt` loop and
   `Character.isDigit` / `isLetter`. Test with a small `main` first.
3. `SessionManager`: `HashMap` username → `ClientHandler`, used only in `synchronized`
   methods. Check-and-insert in one synchronized method blocks a double login.
4. LOGIN: check password, register session, reply
   `employeeNumber|fullName|branchId|role|admin`. One clear `LoginFailedException` message
   per failure. LOGOUT and disconnect remove the session.
5. Admin menu: create / edit / disable accounts, change the policy.
6. Role-based access: the client shows only allowed actions (`MenuSection.isAllowed`), and
   the server checks again on every command (`Permissions`, Proxy pattern idea).

## Watch out for

- A client that crashes without logging out: Part 1's `finally` must call your logout, or
  the user is locked out until restart.
- Password hashing (SHA-256) is not in the lectures; add only if the team can explain it.

## Done when

A second login of the same user from another client is refused, a weak password is
rejected, and a cashier sees a different menu from a shift manager.
