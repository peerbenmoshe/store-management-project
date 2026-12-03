# Store chain system: requirements and scope

Dec 3, 2026 · @Pe'er Ben Moshe

## Summary

You are building a client-server management system for a chain of clothing stores (HIT, Algorithmic Java Development, Semester A 2026, lecturer Roy Zimon). One server holds all the data; every employee runs a console client that connects to it over sockets.

The hard constraints, straight from the spec:

- Client-server architecture (requirement 1). This is what forces threads: the server must serve many clients at once.
- Each branch's stock and the chain's customer list must update live for every logged-in employee after every change.
- The chat must use a waiting queue and a design pattern from self-study.
- The same user can't log in, or chat, from two computers at once.
- Clean, documented OOP code, plus test files when the lecturer asks for them.

One note: the spec itself never says "console". That constraint came from you, and it was confirmed on 2026-12-03: the whole project is a console app. The spec does say reports open in Notepad, which assumes Windows.

## Required features

Ten numbered requirements plus a few goals listed above them. The numbers below match the spec.

| # | Feature | What it actually means to build |
| --- | --- | --- |
| 1 | Client-server | A server with a `ServerSocket` and a thread per connected client; a console client per employee; a message protocol between them |
| 2 | Login screen | Username and password check against the server; block a second login of the same user from another computer |
| 3 | Admin screen | Create and edit employee accounts, and set a password policy (length, digits, and so on) |
| 4 | Branch-scoped view | After login, each user sees the data of their own branch, filtered by user type |
| 5 | Branch inventory | Show stock, buy (restock) and sell products; every employee in that branch sees the change right away |
| 6 | Chain-wide customers | Full name, ID, phone, type (New, Returning, VIP). One class per type, each with its own promotion, and the purchase runs the rule of the customer's type. Updates reach every employee in the chain |
| 7 | Reports | Sales count per branch; sales by product(s) or category(ies); a daily report; open the report in Notepad |
| 8 | Employee management | Full name, ID, phone, bank account number, branch, employee number, role (shift manager, cashier, seller) |
| 9 | Chat | One-to-one chat with an employee in another branch; a shift manager can join an existing chat; a queue finds a free employee; if none is free the server keeps a waiting list, and when someone frees up they get a notice and can call back. Must use a design pattern. No chatting from two computers at once |
| 10 | Logs | Log by action type: employee registration, customer registration, purchases and sales, chat details, with an option to save the chat text |

Two goals at the top of the spec add to this: sales statistics with "a bit of privacy for employees", and a chat line that says that after the connection ends there is no link to the server, but it knows users X and Y are busy. The chat line is now settled (2026-12-03): once two users are matched, their chat flows directly between their two clients, not through the server, while the server keeps track of who is busy. The privacy goal is still an open question for the lecturer.

## Entities

These are my suggested classes, not names from the spec. Requirement 6 is the only place the spec dictates a class structure: one class per customer type.

| Entity | Key fields | Notes |
| --- | --- | --- |
| `Branch` | id, name | Owns its own inventory |
| `Product` | sku, name, category, price | Category drives the category report |
| `StockItem` | branch, product, quantity | Inventory is per branch |
| `Employee` | full name, ID, phone, bank account, branch, employee number, role | `Role` enum: shift manager, cashier, seller |
| `UserAccount` | username, password (hashed), employee, isAdmin | Checked against the password policy |
| `Customer` (abstract) | full name, ID, phone | Subclasses `NewCustomer`, `ReturningCustomer`, `VipCustomer`, each overriding the discount or promotion logic |
| `Sale` | date, branch, employee, customer, items, total | The source of every report |
| `ChatSession` | participants, messages, start and end time | Two people, three once a manager joins |
| `ChatRequest` | requester, target branch, time | What sits in the waiting list |
| `LogEntry` | time, `LogType`, details | `LogType` enum: employee, customer, sale, chat |

On the server, group the logic into services, each a Singleton (lecture 08): `AuthService` (logins and the active-session registry), `InventoryService`, `CustomerService`, `SalesService` and reports, `ChatService`, and a `Logger`. Store data in plain text files with `PrintWriter` and `Scanner`, as in lecture 04; that lecture says databases aren't taught in this course. The abstract `Customer` with three subclasses is lecture 07 (abstract classes, polymorphic collections) applied directly.

## Concurrency points

The key idea: each client needs two threads, so an employee can chat and sell at the same time. Think of a waiter with an earpiece. They take orders at the table (the input thread) while the kitchen can talk to them at any moment (the listener thread). Lecture 10 lists exactly this: a client that sends and listens at the same time.

Every tool below comes from lectures 09 (Threads) and 10 (Client-Server).

| Where | What runs in parallel | Tool from the course |
| --- | --- | --- |
| Server accept loop | One handler per connected client | `ServerSocket` + `new Thread(new Runnable() {...})` per client, as in lecture 10 |
| Client | Console input thread, plus a listener thread for pushed updates, chat messages and notices | Two threads per client; hand replies to the menu thread with `wait`/`notify` or `ArrayBlockingQueue` |
| Connected clients list | Clients joining while a broadcast loops over the list | Lecture 10's `Vector` of connections, looped inside a `synchronized` block (lecture 09, synchronized collections) |
| Branch stock | Two employees selling the last item at once (a race condition, lecture 09) | A `synchronized` block on that branch's stock object; check and decrement inside it |
| Customer list | Adds and edits from every branch | A `HashMap` keyed by ID, used only inside `synchronized` methods |
| Active sessions | The same user logging in from two computers | A `synchronized` method that checks and adds in one step |
| Live updates | Pushing stock changes to the branch and customer changes to everyone | Observer pattern (lecture 08) on top of lecture 10's broadcast |
| Chat waiting list | Requests arriving while employees free up | A queue inside a `synchronized` chat Mediator (lecture 08) |
| Logs | Every thread writing at once | One logger thread fed by a queue (producer and consumer with `wait`/`notify` or `ArrayBlockingQueue`) |
| Reports | Reading sales while new sales come in | Read from a copy made inside `synchronized` |

Two things often get missed. First, when a client disconnects, the server must remove the session and mark that user free in the chat matcher, in a `finally` block (lecture 03). Second, in a console, incoming chat lines will print over the menu the user is typing in, so plan a simple way to show them (for example, a separate chat mode).

## Questions for the lecturer

The spec leaves these open. The first five change the design the most.

- [x] Storage: lecture 04 says databases aren't taught, so we plan on text files. Is that fine, and must data survive a server restart?

  Answered 2026-12-03: data is stored in files. Surviving a restart wasn't required, but it's cheap here (every service loads its file on start), so we do it.
- [x] Chat goal: what does "at the end of the connection there is no link to the server, but it knows X and Y are busy" mean? Is the chat peer-to-peer once two users are matched?

  Answered 2026-12-03: yes. The chat between X and Y does not flow through the server, but the server knows they are connected. The server matches people and keeps the waiting queue; the two clients then talk over their own socket.
- [ ] Chat matching: does an employee ask for a specific branch and get any free employee there? Is "free" the same as "not in a chat"?
- [ ] Customer types: what are the actual promotions for New, Returning and VIP? Does a customer move up a type on their own?
- [ ] We plan Mediator, Observer and State from lecture 08 for the chat. Is that what you expect?
- [ ] "Buy and sell": is buying restocking from a supplier? Does every sale need a registered customer?
- [ ] Sales statistics "with a bit of privacy for employees": what should be hidden, and from whom?
- [ ] Shift manager joining a chat: any chat in their branch? Can the other side see them?
- [ ] Duplicate login: reject the new login, or kick the old one?
- [ ] Password policy: which rules? Is the admin also an employee?
- [ ] Roles: should cashier, seller and shift manager have different permissions?
- [ ] Reports: is writing a .txt and opening it with `notepad.exe` fine? Daily only, or date ranges too?
- [ ] Tests: JUnit? Which parts?
- [ ] Allowed Java version and libraries (Gson, JUnit)? Number of branches and seed data?
- [ ] Deadline, team size and how to submit?

## Suggested build order

Build the core without networking first, then add the network, then the risky chat last. Each step leaves something that runs.

1. Domain model (entities, customer type classes, enums) with unit tests. No sockets yet.
2. Storage to files, with load and save.
3. Server and client skeleton: `ServerSocket`, a handler thread per client, a simple protocol, the client menu, and the client listener thread.
4. Login, the active-session registry with the duplicate-login block, and the admin screen with the password policy.
5. Logger, early, so every later feature logs from day one.
6. Employee management.
7. Inventory and sales with per-branch locks, and live push to the branch.
8. Customers with the type-based purchase rules, and live push to everyone.
9. Reports, written to .txt and opened in Notepad.
10. Chat: matching, the waiting queue, the free-up notice and callback, and the manager joining.
11. Hardening: disconnects, a test with several clients at once, Javadoc and cleanup.

Chat is the riskiest part and depends on answers from the lecturer, so ask those questions before step 10.
