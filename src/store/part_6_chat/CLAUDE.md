# Part 6: Chat (owner: Pe'er), package `store.part_6_chat`

Completes requirement 9.a-9.f: cross-branch 1:1 chat, the waiting queue, the callback
notice, a shift manager joining, saving chats. 9.g (no chat from two computers) comes free
with Part 2's duplicate-login block. Hardest single feature, so this part has nothing else.

Think of it like a switchboard operator: you call another branch, the operator (server)
finds a free agent and gives you their direct number, and from then on you talk to them
directly. The operator doesn't listen in, but its board shows that both lines are busy.
If nobody is free, your name goes on a list, and the first agent to hang up sees
"Dana from Branch 1 tried to reach you" and can call back.

## Decided (2026-12-03): chat text goes client to client, not through the server

The spec's goals say: "at the end of the connection there is no link to the server, but it
knows that users X and Y are busy". Pe'er confirmed the reading: the server matches people
and tracks who is busy, and the messages flow directly between the two clients.

## What this part owns (Team API, binding)

- `ChatMessage` in `store.common` (String fromName, String text, LocalDateTime time).
- `ChatMediator` (Singleton) with `synchronized void userOnline(Employee e)` and
  `synchronized void userOffline(Employee e)`. Part 2 calls these right after login and
  right before logout or disconnect. Do not rename them.
- `ChatModule.registerAll()`: registers the CHAT_* handlers with `RequestRouter`.
- Commands: CHAT_READY, CHAT_REQUEST, CHAT_LEAVE, CHAT_LIST, CHAT_JOIN, CHAT_CALLBACK,
  CHAT_SAVE. Pushes: PUSH|CHAT_START, PUSH|CALLBACK.
  Exact fields and replies are in `docs/TEAM_API.md`. Do not change them alone.
- The client side: the chat `ServerSocket`, the direct peer connections, the chat menu
  (a `MenuSection`) and the push listeners for the chat pushes.

## What this part uses (call only these)

- Part 2 (Moshe): `SessionManager.getOnlineInBranch(branchId)`, `getHandler(employeeNumber)`,
  `isOnline(employeeNumber)`, and `Permissions.requireLogin / requireRole`.
- Part 5 (Tomer): `Logger.log(LogType.CHAT, text)` and `Logger.saveChat(chatId, messages)`.
- Part 1 (Yuri): `CommandHandler`, `RequestRouter`, `ClientHandler.send`,
  `ClientHandler.getRemoteHost`, `ClientConnection.request`, `addPushListener`,
  `MenuSection`, `ClientMain.registerMenu`, `ClientMain.getCurrentUser`.

Until those parts are real, use their stubs. A fake `getOnlineInBranch` that returns two
test employees is enough to build and test the whole queue.

## How a chat runs

1. After login, the client opens `new ServerSocket(port)` on its own thread and sends
   `CHAT_READY|port`. The server stores the client's host (`getRemoteHost()`) and port.
2. Dana sends `CHAT_REQUEST|2`. The server finds a FREE employee in branch 2 (Avi), marks
   both IN_CHAT, pushes `PUSH|CHAT_START|chatId|Dana|1` to Avi, and replies to Dana
   `CONNECTED|chatId|aviHost|aviPort|Avi|2`.
3. Dana's client opens `new Socket(aviHost, aviPort)` and sends `HELLO|chatId|Dana|1`.
   From now on chat lines go Dana <-> Avi only. The server is not involved.
4. When either side types `/exit` (or the socket closes), each client sends
   `CHAT_LEAVE|chatId` to the server. The server marks that person FREE, logs the chat,
   and checks the waiting queue (PUSH|CALLBACK).
5. A shift manager sends `CHAT_LIST`, then `CHAT_JOIN|chatId`, gets the host and port of
   the chat's host (Avi, the one who accepted), and connects there like Dana did.

Peer lines (client to client, owned by this part only; same `|` rules as the Team API):

```
HELLO|chatId|name|branchId     first line after connecting
MSG|name|text                  one chat message
JOINED|name                    host tells the others a manager joined
BYE|name                       someone left
```

Port choice: the simplest lecture-only rule is a fixed formula, for example
`9000 + employeeNumber`, so several clients on one PC never collide (Part 2 blocks a
double login, so the number is unique). `new ServerSocket(0)` with `getLocalPort()` also
works but is not in lecture 10: mark it `// NOT FROM LECTURES:` if you use it.

## Design (requirement 9.f: must use a design pattern, lecture 08)

- Mediator (server): `ChatMediator` is the one place that decides who talks with whom.
  Employees never pick each other; they ask the mediator, which matches them.
- Mediator (client): the host's `ChatRoom` holds every connection to it (2 people, 3 with a
  manager) and forwards each `MSG` to the others. That is how the manager sees both sides.
- Observer: waiting employees are observers; when someone in the target branch becomes
  free, they are notified (PUSH|CALLBACK).
- State: each online employee is FREE or IN_CHAT; what a request does depends on it.

Be ready to name and explain all of them in the presentation.

## Build order

1. Server: FREE / IN_CHAT state per online employee, plus their chat host and port
   (`HashMap<Integer, ...>` by employee number), filled by `userOnline` / `userOffline`
   and CHAT_READY.
2. Client: chat `ServerSocket` thread that accepts connections (lecture 10), one reader
   thread per peer connection, `ChatRoom` that forwards lines. Test it first with two
   clients and a hard-coded host and port, without the server.
3. CHAT_REQUEST: find a FREE employee in the target branch; if found, mark both IN_CHAT,
   create the session record (chatId, participants, start time), push CHAT_START to the
   picked one, reply `CONNECTED|...`.
4. Nobody free: add a `ChatRequest` to that branch's queue (`LinkedList` as FIFO,
   lecture 05), reply `QUEUED`.
5. CHAT_LEAVE (and `userOffline`): mark FREE, close the session record when it's empty,
   log it, check that branch's queue and push CALLBACK. The user answers with
   CHAT_CALLBACK.
6. CHAT_LIST / CHAT_JOIN: a shift manager joins an open chat with someone in their branch.
7. Client chat mode: while chatting, incoming lines print freely and `/exit` leaves.
   This keeps chat text from printing over a menu.
8. Saving: the client keeps its own `Vector<ChatMessage>`; on save it sends
   `CHAT_SAVE|chatId|time,fromName,text;...` and the server calls `Logger.saveChat`.

## Thread-safety rules for this package

- Server: all matching logic (ready, request, leave, join, callback, disconnect) goes
  through `synchronized` methods on the single `ChatMediator`, so a request and a
  "became free" event can never interleave (lecture 09).
- Server: change state inside the lock, call `send` after it (root CLAUDE.md rule).
- Client: the `ChatRoom`'s list of connections is touched by several reader threads, so
  use it only inside `synchronized` and loop over it inside `synchronized (list)`.
- One lock at a time. Never lock a connection and then the room in another order: that is
  the dining philosophers deadlock from lecture 09.

## Edge cases to handle

- A peer's program crashes: the other side's `readLine()` returns null, so it shows
  "Avi left the chat" and sends CHAT_LEAVE. The server also hears `userOffline` for the
  crashed one.
- The host leaves while a manager is in: everyone's connection closes, and each sends
  CHAT_LEAVE.
- A queued requester logs out before being called back: drop their request.
- Requesting your own branch, or a branch with nobody online: reply with a clear ERROR or
  QUEUED, as the team agrees.
- The connect fails (wrong host, firewall): tell the user and send CHAT_LEAVE so both are
  FREE again.
- Chat text may not contain `|`, `;` or `,` (the client replaces them with a space).

## Open questions for the lecturer (affect this part)

- Does a request go to a branch, with any free employee answering? Is "free" the same as
  "not in a chat"?
- Is Mediator + Observer + State what the lecturer expects?
- Can a shift manager join any chat in their branch, and does the other side see it?

## Done when

Two clients in different branches chat directly (the server shows them busy); a third
request waits in the queue and gets the callback notice when a chat ends; a shift manager
can join; the chat appears in the log and can be saved.
