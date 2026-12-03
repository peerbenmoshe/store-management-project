# Part 6: Chat (owner: Pe'er), package `store.part_6_chat`

Completes requirement 9.a-9.f: cross-branch 1:1 chat, the waiting queue, the callback
notice, a shift manager joining, saving chats. 9.g (no chat from two computers) comes free
with Part 2's duplicate-login block. Hardest single feature, so this part has nothing else.

Think of it like a call center: you call another branch; if an agent is free you're
connected; if not, your name goes on a list, and the first agent to hang up sees
"Dana from Branch 1 tried to reach you" and can call back.

## What this part owns (Team API, binding)

- `ChatMessage` in `store.common` (String fromName, String text, LocalDateTime time).
- `ChatMediator` (Singleton) with `synchronized void userOnline(Employee e)` and
  `synchronized void userOffline(Employee e)`. Part 2 calls these right after login and
  right before logout or disconnect. Do not rename them.
- `ChatModule.registerAll()`: registers the CHAT_* handlers with `RequestRouter`.
- Commands: CHAT_REQUEST, CHAT_SEND, CHAT_LEAVE, CHAT_LIST, CHAT_JOIN, CHAT_CALLBACK,
  CHAT_SAVE. Pushes: PUSH|CHAT_START, PUSH|CHAT, PUSH|CHAT_END, PUSH|CALLBACK.
  Exact fields and replies are in `docs/TEAM_API.md`. Do not change them alone.
- The client-side chat menu (a `MenuSection`) and the push listeners for the chat pushes.

## What this part uses (call only these)

- Part 2 (Moshe): `SessionManager.getOnlineInBranch(branchId)`, `getHandler(employeeNumber)`,
  `isOnline(employeeNumber)`, and `Permissions.requireLogin / requireRole`.
- Part 5 (Tomer): `Logger.log(LogType.CHAT, text)` and `Logger.saveChat(chatId, messages)`.
- Part 1 (Yuri): `CommandHandler`, `RequestRouter`, `ClientHandler.send`,
  `ClientConnection.request`, `addPushListener`, `MenuSection`, `ClientMain.registerMenu`.

Until those parts are real, use their stubs. A fake `getOnlineInBranch` that returns two
test employees is enough to build and test the whole queue.

## Design (requirement 9.f: must use a design pattern, lecture 08)

- Mediator: `ChatMediator` on the server relays every message between participants.
  Participants never talk to each other directly.
- Observer: waiting employees are observers; when someone in the target branch becomes
  free, they are notified (PUSH|CALLBACK).
- State: each online employee is FREE or IN_CHAT; what a request does depends on it.

Be ready to name and explain all three in the presentation.

## Build order

1. FREE / IN_CHAT state per online employee (`HashMap<Employee, State>`), filled by
   `userOnline` / `userOffline`.
2. `ChatSession` (chatId, participants, `Vector<ChatMessage>`); the mediator relays each
   message to every participant with `ClientHandler.send`.
3. CHAT_REQUEST: find a FREE employee in the target branch; if found, mark both IN_CHAT,
   start the session, push CHAT_START to both, reply `CONNECTED|chatId`.
4. Nobody free: add a `ChatRequest` to that branch's queue (`LinkedList` as FIFO,
   lecture 05), reply `QUEUED`.
5. When an employee becomes FREE (chat ends, or login), check their branch's queue and
   push CALLBACK to them. They answer with CHAT_CALLBACK.
6. CHAT_LIST / CHAT_JOIN: a shift manager joins an open chat in their branch as a third
   participant.
7. Client chat mode: while chatting, incoming lines print freely and `/exit` leaves
   (sends CHAT_LEAVE). This keeps chat text from printing over a menu.
8. Log each chat (who, when, how long) via the Logger; save the full text on CHAT_SAVE.

## Thread-safety rules for this package

- All matching logic (request, became free, leave, join, disconnect) goes through
  `synchronized` methods on the single `ChatMediator`, so a request and a "became free"
  event can never interleave (lecture 09).
- One lock (the mediator) only. Never lock a session and then the mediator in another
  order: that is the dining philosophers deadlock from lecture 09.
- Ideally don't call `send` while holding the mediator lock for long; if you do, keep it
  short (`ClientHandler.send` is itself synchronized per client).

## Edge cases to handle

- A user disconnects mid-chat: tell the partner (PUSH|CHAT_END with a reason), set them
  FREE, and check the queue again.
- A queued requester logs out before being called back: drop their request.
- Requesting your own branch, or a branch with nobody online: reply with a clear ERROR or
  QUEUED, as the team agrees.
- Chat text may not contain `|`, `;` or `,` (the client replaces them with a space).

## Open questions for the lecturer (affect this part)

- Does a request go to a branch, with any free employee answering? Is "free" the same as
  "not in a chat"?
- What does "at the end of the connection there is no link to the server, but it knows X
  and Y are busy" mean? Peer-to-peer after matching? (The plan relays through the server.)
- Is Mediator + Observer + State what the lecturer expects?
- Can a shift manager join any chat in their branch, and does the other side see it?

## Done when

Two clients in different branches chat; a third request waits in the queue and gets the
callback notice when a chat ends; a shift manager can join; the chat appears in the log.
