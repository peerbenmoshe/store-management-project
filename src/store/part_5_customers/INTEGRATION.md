# Part 5 integration: customers and logs

Owner: Tomer (TeamMember#5) · 2026-12-25

Mainly for Yuri (Part 1, server and client) and Eliran (Part 4, inventory and sales).
It says what Part 5 already gives and what each of you must call so customers and logs work
in the full system. Everything here is already in the Team API (`docs/TEAM_API.md`); this
file only shows where and in which order. The one exception is `Logger.shutdown()`, a
proposed addition (section 2).

Code: branch `part5-customers-tomer`, folder `src/store/part_5_customers`. The shared
customer classes are in `src/store/common`.

## 1. What is ready

All of Part 5 is written to the Team API and tested with small `main` tests
(`LoggerTest`, `CustomerServiceTest`). Parts 1 and 2 are not pushed yet, so the commands
and the menu were tested against local stand-ins of their Team API signatures (not committed).

| Class | Package | What it does |
|---|---|---|
| `Customer` (abstract), `NewCustomer`, `ReturningCustomer`, `VipCustomer` | `store.common` | A customer of the chain. Each type returns a different price from `calculatePrice(base)`: now 5%, 10% and 15% off (placeholders until the lecturer answers) |
| `LogType` | `store.common` | `LOGIN, EMPLOYEE, CUSTOMER, SALE, CHAT`, one log file per type |
| `CustomerService` | `store.part_5_customers` | Singleton. All customers in a `TreeMap` by ID, saved to `data/customers.txt` |
| `CustomerFactory` | `store.part_5_customers` | Builds the right subclass from NEW / RETURNING / VIP and checks the details |
| `Logger` | `store.part_5_customers` | Singleton. `log` never blocks and never throws; one thread writes `data/logs/<TYPE>.log` |
| `CustomerModule` | `store.part_5_customers` | Registers `CUST_ADD`, `CUST_UPDATE`, `CUST_LIST` and sends `PUSH\|CUSTOMER` |
| `CustomerMenu` | `store.part_5_customers` | The client's "Customers" section (`MenuSection`); listens for `PUSH\|CUSTOMER` |

Test customers (already in `data/customers.txt`, so everyone tests against the same IDs):

| ID | Name | Type | Pays for a 100 item |
|---|---|---|---|
| `111111111` | Dana Levi | NEW | 95 |
| `222222222` | Avi Cohen | RETURNING | 90 |
| `333333333` | Noa Mizrahi | VIP | 85 |
| `444444444` | Ron Shapira | NEW | 95 |
| `555555555` | Tamar Ben David | RETURNING | 90 |

## 2. For Yuri (Part 1): server and client

### Server start

Load the customers and register the commands, like the other parts:

```java
CustomerService.getInstance().load();
CustomerModule.registerAll();
```

`Logger` needs no start call. It is created the first time `Logger.getInstance()` is called,
creates the folders `data/logs` and `data/chats` itself, and starts its writer thread.

### Server shutdown

```java
CustomerService.getInstance().save();
// ... save() of the other parts ...
Logger.getInstance().shutdown();   // last: writes what is left in the queue, stops the thread
```

> `shutdown()` is not in the Team API yet; I propose adding it. Without the call, the log's
> writer thread keeps waiting for entries, so the program does not end when `main` ends
> (lecture 09: interrupt and join). If the server closes with `System.exit`, still call it
> first: it writes the entries still in the queue to the files.

### What Part 5 needs from you (the branch does not compile without it)

- In `store.common`: `StoreException`, `NotFoundException`, `InvalidInputException`
  (and Moshe's `PermissionDeniedException`).
- Server: `Persistable`, `CommandHandler`, `RequestRouter`, `ClientHandler`, `Server.sendToAll`.
- Client: `ClientConnection.request` and `addPushListener`, `PushListener`, `MenuSection`.

Used exactly as the Team API signatures say. Adi (Part 3) and Pe'er (Part 6) need the same classes.

### Three things to know

1. **`Server.sendToAll` is also called from a thread that is not a client's thread.** When a
   customer moves up a type after a purchase, `CustomerService` sends the push from a short
   thread of its own, so no message is sent while a lock is held. So `sendToAll` must loop
   over the client list inside `synchronized` (as CLAUDE.md says).
2. **Empty reply.** `CUST_LIST` with no customers returns an empty string, so the line is
   `OK|`. Note that `"OK|".split("\\|")` gives an array of length 1, so `request` must
   return `""` (for example with `substring(3)`) and not crash.
3. **Command words.** For now they are constants in `CustomerModule` (`CUST_ADD`,
   `CUST_UPDATE`, `CUST_LIST`, and the push type `PUSH_CUSTOMER = "CUSTOMER"`). When you
   create `store.common.Protocol`, tell me the names and I will switch to it.

### Client

```java
ClientMain.registerMenu(new CustomerMenu());
```

`CustomerMenu`'s constructor calls
`ClientConnection.getInstance().addPushListener("CUSTOMER", ...)`, so create it after
`ClientConnection` exists. The notice is printed on your listener thread, not on the menu
thread. The section is shown to every logged-in user, because customers are chain-wide.

## 3. For Eliran (Part 4): selling

Requirement 6: "the purchase action buys/sells according to the customer's track". In
practice, three calls inside `InventoryService.sell(...)`:

```java
// 1. Before the sale: find the customer (throws NotFoundException with a readable message)
Customer customer = CustomerService.getInstance().findById(customerId);

// 2. The price: no check of the customer's type (polymorphism, lecture 07)
double unitPrice = customer.calculatePrice(product.getPrice());
// ... lower the stock, build the SaleItem with unitPrice, and the Sale ...

// 3. After the sale succeeded
CustomerService.getInstance().recordPurchase(customerId, sale.getTotal());
Logger.getInstance().log(LogType.SALE, "Sale " + sale.getSaleId() + " ...");
```

- **Do not check the type.** No `instanceof` and no `getType()` to work out the price. Each
  class knows its own deal, and that is exactly what the lecturer wants to see.
- **`unitPrice` in `SaleItem` is the price after the deal**, so Adi's reports add up what
  the customer really paid.
- **`recordPurchase` only after a successful sale.** If `OutOfStockException` is thrown, do
  not call it. For now it moves a NEW customer to RETURNING after the first purchase
  (placeholder rule until the lecturer answers).
- **You may call it while holding `InventoryService`'s lock.** `CustomerService` never calls
  `InventoryService`, so the locks are always taken in the same order (inventory, then
  customers) and cannot deadlock (lecture 09, dining philosophers). The upgrade's push is
  sent from a separate thread too.
- **`Logger.log` is safe inside a lock:** it only puts an entry in a queue and returns at
  once; it never blocks and never throws. The text is one line; line breaks become spaces.

## 4. Logger for the whole team

| Who | Calls | When |
|---|---|---|
| Moshe (2) | `log(LogType.LOGIN, ...)` | Login and logout |
| Adi (3) | `log(LogType.EMPLOYEE, ...)` | Add, update and remove an employee (already in the code) |
| Eliran (4) | `log(LogType.SALE, ...)` | Every sale |
| Tomer (5) | `log(LogType.CUSTOMER, ...)` | Add and update a customer (already in the code) |
| Pe'er (6) | `log(LogType.CHAT, ...)`, `saveChat(chatId, messages)` | Chat details and saving chat text (already in the code) |

Each line in a log file is `time,text`, for example
`2026-12-24T23:40,Customer added: 666666666 Gal Or (NEW)`. `saveChat` writes
`data/chats/<chatId>.txt` (one line per message: `time,fromName,text`) and adds a line to the
CHAT log.

## 5. Open questions

| Question | For | Now |
|---|---|---|
| What are the real deals of each customer type? | Lecturer | 5% / 10% / 15%, one number in each class |
| Does a customer move up a type automatically? | Lecturer | NEW becomes RETURNING after the first purchase; VIP by hand with `CUST_UPDATE` |
| Add `Logger.shutdown()` to the Team API? | Whole team | In the code, waiting for agreement |
| May a sale have no registered customer? | Eliran and the team | `SELL` always has a `customerId`; if allowed, agree on a value (for example empty) that skips `findById` |

Questions or change requests: write to me in the group. A signature change goes through the
whole team and the Team API first.
