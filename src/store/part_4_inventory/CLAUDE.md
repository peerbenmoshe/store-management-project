# Part 4: Inventory and sales (owner: Eliran), package `store.part_4_inventory`

Completes requirement 5 (per-branch inventory: show, buy/restock, sell, live updates) and
the sale records that reports depend on.

## What this part owns (Team API, binding)

- `Branch`, `Product`, `StockItem`, `Sale`, `SaleItem` (in `store.common`),
  `InventoryService` (Singleton, Persistable), `OutOfStockException`,
  `InventoryModule.registerAll()`.
- Commands STOCK_LIST, SELL, RESTOCK. Push PUSH|STOCK. Files `branches.txt`,
  `products.txt`, `stock.txt`, `sales.txt`.
- Part 3 calls `getSalesCopy`, `getAllProducts`, `getAllBranches`. Keep signatures exactly.

## What this part uses (call only these)

- Part 5 (Tomer): `CustomerService.findById`, `recordPurchase`, `Customer.calculatePrice`
  (polymorphism, lecture 07: don't care which customer type), `Logger.log(LogType.SALE, ...)`.
- Part 2 (Moshe): `Permissions`. Part 1 (Yuri): plumbing, `Server.sendToBranch`.

Work alone against their stubs (a customer stub that returns the base price is enough).

## Lectures to study first

09 Threads (race conditions, synchronized, join), 03 Exceptions, 05 Collections, 04 Files.

## Build order

1. Entities with `save(PrintWriter)` + `Scanner` constructor; products in the seed data.
2. `InventoryService` with `getStock`, `restock`, `sell`. Test with a small `main`.
3. `Sale` / `SaleItem` (LocalDateTime). Give Part 3 a fake `getSalesCopy()` in week 1.
4. Price via `customer.calculatePrice(basePrice)`.
5. One lock per branch (below).
6. After every change: `Server.sendToBranch(branchId, "PUSH|STOCK|sku|newQuantity")`.
7. Log each sale and restock.

## Thread-safety rules

- `synchronized (branchStock)` around check-and-change, so two cashiers can't sell the last
  shirt twice. Branches don't block each other.
- Broadcast AFTER leaving the lock, never inside it.
- `getSalesCopy()` builds the copy inside `synchronized` on the sales list.

## Open questions for the lecturer

Is "buy" restocking from a supplier? Does every sale need a registered customer?

## Done when

Two clients in the same branch see each other's sales instantly, a client in another branch
doesn't, and a test with 10 threads buying the same item (then `join`) never goes below zero.
