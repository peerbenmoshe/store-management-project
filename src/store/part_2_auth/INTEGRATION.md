# Integration: login, admin and permissions

## Demo users

They are in `data/users.txt`. The password of every employee is `Shop2026`.

| Username | Employee | Branch | Role |
|---|---|---|---|
| noa | 1001 | 1 | SHIFT_MANAGER |
| yossi | 1002 | 1 | CASHIER |
| maya | 1003 | 1 | SELLER |
| dan | 2001 | 2 | SHIFT_MANAGER |
| shira | 2002 | 2 | SELLER |
| avi | 3001 | 3 | SHIFT_MANAGER |
| tamar | 3002 | 3 | CASHIER |
| admin (password `Admin2026`) | 9000 | 1 | SHIFT_MANAGER, admin |


## How to connect

**Server**, before the files are loaded:

```java
AuthModule.registerAll();
DataStore.getInstance().register(EmployeeService.getInstance());
```

`registerAll` also registers `AccountService` in `DataStore`, and logs out a client that disconnects.

**Client:**

```java
AuthMenu.register();
```

## What other parts can call

- `Permissions.requireLogin`, `requireAdmin`, `requireRole`: call one of them first in every command.
  `requireRole` checks the role only, so an admin does not pass automatically.
- `SessionManager.getInstance()`: `isOnline`, `getOnlineInBranch`, `getHandler`.

## Not in TEAM_API.md yet

New commands, for an admin only:

| Command | Reply | Notes |
|---|---|---|
| `USER_UPDATE\|username\|password\|employeeNumber\|admin` | `updated` | An empty value stays as it was |
| `USER_BLOCK\|username\|blocked` | `saved` | `true` blocks, `false` removes the block |

The command words are in `AuthCommands` until they are added to `Protocol`.

New file: `data/blocked.txt`, one blocked username in each line. It exists only when a user is blocked.

Methods that this code uses: `Server.addDisconnectListener`, `DataStore.register`,
`ClientMain.setCurrentUser`.

## Good to know

- Log out closes the client program, because the chat starts only once for each program.
- A block, or a change of an employee's role or branch, takes effect at the next login.
- An admin cannot block himself or remove his own admin permission.
- A new password policy applies to new passwords only. Existing passwords still work.

## Tests

The tests are in `test/store/part_2_auth`. Run from the project folder (Windows):

```
javac -d out -sourcepath "src;test" test/store/part_2_auth/SessionManagerTest.java
java -cp out store.part_2_auth.SessionManagerTest
```

`AuthModuleTest`, `AuthModuleAdminTest` and `AuthModuleEditTest` need the inventory code to compile.