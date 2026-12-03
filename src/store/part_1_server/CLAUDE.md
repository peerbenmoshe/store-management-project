# Part 1: Core server, client and networking (owner: Yuri)

Packages `store.part_1_server` and `store.part_1_client`. This file covers both;
`src/store/part_1_client/CLAUDE.md` imports it, so Claude Code loads it in either folder.

Completes requirement 1 (client-server), data storage, and final integration. This is the
road everyone else drives on, so it goes first.

## What this part owns (Team API, binding)

- Server: `CommandHandler`, `RequestRouter` (Singleton), `ClientHandler`, `Server.sendToBranch`
  / `sendToAll`, `Persistable`, the `DataStore` and the seed data folder `data/`.
- Client: `ClientConnection` (Singleton), `PushListener`, `MenuSection`, `ClientMain`.
- `store.common.Protocol` constants, `NotFoundException`, `InvalidInputException`.
- Calling every part's `registerAll()` and `load()` on start, and `save()` on shutdown.

Other parts only plug in through these. Do not change a signature without team agreement.
Work alone first with one fake command (PING → pong).

## Lectures to study first

10 Client-Server (all of it), 09 Threads (Runnable, anonymous classes, synchronized
collections), 04 Files, 08 Design patterns (Command, Observer).

## Build order

1. Run lecture 10's `BroadcastMultiClientServer` unchanged: `ServerSocket` on port 7000,
   `new Thread(new Runnable() {...})` per `accept()`.
2. Turn lecture 10's `SocketData` into `ClientHandler`, which also remembers the logged-in
   `Employee` and admin flag, and gives Part 6 `getRemoteHost()`
   (`socket.getInetAddress().getHostAddress()`) so clients can chat directly.
3. `Protocol` constants + `RequestRouter` mapping command word → `CommandHandler`
   (Command pattern, like lecture 08's calculator). Catch `StoreException` in one place and
   reply `ERROR|message`; otherwise reply `OK|` + the handler's result.
4. Client: a listener thread reads every server line. `PUSH|` lines go to the registered
   `PushListener`s at once; other lines are replies, handed to the menu thread through an
   `ArrayBlockingQueue` or `wait`/`notify` (lecture 09).
5. `sendToBranch` / `sendToAll` built on lecture 10's broadcast (Observer pattern).
6. Storage: load every `.txt` on start with `Scanner`, save with `PrintWriter` (lecture 04).
   Commit the seed data.
7. From week 3, merge part branches into `main` and run the end-to-end demo often.

## Thread-safety rules

- Loop over `allConnections` only inside `synchronized (allConnections)`.
- `ClientHandler.send()` is `synchronized`, so a reply and a push never mix text.
- In a `finally` block when a client disconnects: remove it from `allConnections` and
  trigger Part 2's logout (which also tells Part 6's `ChatMediator.userOffline`).

## Done when

Two clients connect at once, each gets replies, and a push from one reaches the other while
it sits in a menu.
