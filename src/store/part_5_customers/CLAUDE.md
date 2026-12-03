# Part 5: Customers and logs (owner: Tomer), package `store.part_5_customers`

Completes requirements 6 (chain-wide customers, one class per type with its own deal) and
10 (logs by action type, including saved chat text).

## What this part owns (Team API, binding)

- `Customer` (abstract), `NewCustomer`, `ReturningCustomer`, `VipCustomer`, `LogType`
  (in `store.common`), `CustomerFactory`, `CustomerService` (Singleton, Persistable),
  `Logger` (Singleton), `CustomerModule.registerAll()`.
- Commands CUST_ADD, CUST_UPDATE, CUST_LIST. Push PUSH|CUSTOMER. Files `customers.txt`,
  `logs/<LogType>.log`, `chats/<chatId>.txt`.
- Nearly everyone calls `Logger.log` and `CustomerService`: commit their stubs FIRST, on day
  one if possible. Keep signatures exactly.

## What this part uses (call only these)

Part 2 (Moshe): `Permissions`. Part 1 (Yuri): plumbing, `Server.sendToAll`.

## Lectures to study first

07 Polymorphism, 06 Inheritance, 08 Design patterns (Factory, Singleton, Strategy),
09 Threads (wait/notify, ArrayBlockingQueue), 04 Files.

## Build order

1. Abstract `Customer` with abstract `calculatePrice(double base)` and `getType()`; three
   subclasses, each with its own deal. One `Vector<Customer>` / map holds all three types.
2. Placeholder deals until the lecturer answers, marked as placeholders (e.g. New 5% off,
   Returning 10%, VIP 15%).
3. `CustomerFactory.create(type, ...)` builds the right subclass from the type word
   (Factory Method), used when loading `customers.txt`.
4. `CustomerService`: `HashMap` keyed by ID, used only in `synchronized` methods. Optional
   upgrade New → Returning inside `recordPurchase`.
5. Every customer change: `Server.sendToAll("PUSH|CUSTOMER|...")` (chain-wide list).
6. `Logger`: producer-consumer. `log()` drops a `LogEntry` into an `ArrayBlockingQueue` with
   `offer` (never blocks, never throws); one writer thread `take()`s and appends to the
   file for that type. Stop on interrupt at shutdown.
7. `saveChat(chatId, messages)` for Part 6 (Pe'er) writes `chats/<chatId>.txt`.

## Watch out for

Two branches adding the same customer ID at once: the exists-check and the put happen in
one synchronized method; reject the second with `InvalidInputException`.

## Open questions for the lecturer

What are the real deals for New / Returning / VIP? Does a customer move up automatically?

## Done when

Each customer type gives a different price for the same item, a customer added in one branch
appears for everyone, and the log files show every action type.
