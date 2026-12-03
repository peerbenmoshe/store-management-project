# Final project: who builds what

Dec 3, 2026 · @Pe'er Ben Moshe

This is the map of the six parts. Find your TeamMember number, see what you build and who you depend on, then open the [team plan](https://claude.ai/artifact/WM4gFJ6cDV9zPY4WA8wBxr) for the details. The Team API section of the plan is binding: follow it, or agree with the team before changing it.

## At a glance

TeamMember#1 is the hub: every other part plugs into its server and client. Arrows in the last two columns are code dependencies through the Team API, not order of work; with stubs, everyone starts in week 1.

| Member | Part | Requirements | Relies on | Relied on by |
| --- | --- | --- | --- | --- |
| TeamMember#1 | Core server, client and networking | 1, storage, integration | Nobody (calls each part's `registerAll()`) | #2, #3, #4, #5, #6 |
| TeamMember#2 | Login, admin and permissions | 2, 3, 4, 9.g | #1, #3, #5, #6 | #3, #4, #5, #6 |
| TeamMember#3 | Employees and reports | 8, 7 | #1, #2, #4, #5 | #2 |
| TeamMember#4 | Inventory and sales | 5 | #1, #2, #5 | #3 |
| TeamMember#5 | Customers and logs | 6, 10 | #1, #2 | #2, #3, #4, #6 |
| TeamMember#6 | Chat | 9.a to 9.f | #1, #2, #5 | #2 |

TeamMember#5 should commit the `Logger` and `CustomerService` stubs first, because four parts call them.

## Per member

Section names below are headings in the [team plan](https://claude.ai/artifact/WM4gFJ6cDV9zPY4WA8wBxr); use its outline to jump to them.

### TeamMember#1: core server, client and networking

- **Builds:** the server (`ClientHandler`, `RequestRouter`, `Server.sendToBranch` / `sendToAll`), the console client (`ClientConnection`, `PushListener`, `MenuSection`, `ClientMain`), and loading and saving the data files. Also ClientHandler.getRemoteHost() for #6's direct chat.
- **Relies on:** each part's `registerAll()` and its `Persistable` services. Works alone with a fake `PING` command.
- **Relied on by:** everyone, for the plumbing, `NotFoundException` and `InvalidInputException`. Also owns the Git repo.
- **Read in the plan:** Part 1; Team API: Server plumbing, Client plumbing, Protocol commands, How the parts plug together at the end.

### TeamMember#2: login, admin and permissions

- **Builds:** `UserAccount`, `SessionManager` (no double login), `Permissions` (role menus plus server check), the password policy, the admin menu, `users.txt` and `policy.txt`.
- **Relies on:** #3 `EmployeeService.findByNumber`; #5 `Logger.log`; #6 `ChatMediator.userOnline` / `userOffline`; #1 plumbing.
- **Relied on by:** #3, #4, #5, #6 for `Permissions`; #6 for `SessionManager.getOnlineInBranch` and `getHandler`.
- **Read in the plan:** Part 2; Team API: Services, Protocol commands (`LOGIN`, `LOGOUT`, `USER_ADD`, `POLICY_SET`), Data files.

### TeamMember#3: employees and reports

- **Builds:** `Employee`, `Role`, `EmployeeService`, the employee menu, `ReportService` with the four reports opened in Notepad, and `employees.txt`.
- **Relies on:** #4 `InventoryService.getSalesCopy`, `getAllProducts`, `getAllBranches`; #2 `Permissions`; #5 `Logger.log`; #1 plumbing.
- **Relied on by:** #2 for `EmployeeService.findByNumber` at login.
- **Read in the plan:** Part 3; Team API: Shared entities, Services, Protocol commands (`EMP_*`, `REPORT_*`).

### TeamMember#4: inventory and sales

- **Builds:** `Branch`, `Product`, `StockItem`, `Sale`, `SaleItem`, `InventoryService` (safe sell and restock per branch), live `PUSH|STOCK` updates, and the branches, products, stock and sales files.
- **Relies on:** #5 `CustomerService.findById`, `recordPurchase` and `Customer.calculatePrice`; #5 `Logger.log`; #2 `Permissions`; #1 plumbing.
- **Relied on by:** #3, whose reports read the sales list.
- **Read in the plan:** Part 4; Team API: Shared entities, Services, Protocol commands (`STOCK_LIST`, `SELL`, `RESTOCK`), Data files.

### TeamMember#5: customers and logs

- **Builds:** the abstract `Customer` with New, Returning and VIP subclasses, `CustomerFactory`, `CustomerService`, `PUSH|CUSTOMER`, the `Logger` with `LogType`, and the `customers.txt`, `logs/` and `chats/` files.
- **Relies on:** #2 `Permissions`; #1 plumbing.
- **Relied on by:** #2, #3, #4, #6 for `Logger.log`; #4 for `CustomerService` and pricing; #6 for `saveChat`.
- **Read in the plan:** Part 5; Team API: Services, Stubs, Protocol commands (`CUST_*`), Data files.

### TeamMember#6: chat

- **Builds:** `ChatMessage`, `ChatMediator` on the server (matching, waiting queue, callback, who is busy, manager join), the client side of the direct chat (a chat ServerSocket per client, the peer connections, the chat mode), and the `CHAT_*` commands with their pushes. Chat text goes straight between the two clients, not through the server (decided 2026-12-03).
- **Relies on:** #2 `SessionManager.getOnlineInBranch`, `getHandler` and `Permissions`; #5 `Logger.log` and `saveChat`; #1 plumbing. Works alone with a fake `getOnlineInBranch`.
- **Relied on by:** #2, which calls `userOnline` / `userOffline` at login and logout.
- **Read in the plan:** Part 6; Team API: Services, Protocol commands (`CHAT_*`, `PUSH|CALLBACK`).

## Sections everyone reads

- **The six parts at a glance** and **Shared contracts for week 1:** the split and what is agreed before coding.
- **Team API (binding):** Shared entities, Shared exceptions, Stubs (how to work before the other parts exist), and Changing the API.
- **Lecture map:** which lecture each technique comes from. We use only what the lectures teach.
- **Schedule** and **Questions for the lecturer:** the six-week plan and the open questions that may change parts.

Hebrew versions: [team plan](https://claude.ai/artifact/Kuem89gvAt9fcjFmDjb3MZ) and [requirements](https://claude.ai/artifact/YayP23Gb6rSoVneAJrsqgM).
