# Store chain system: Java course final project

Team of 6 students. Console client-server management system for a chain of clothing
stores (HIT, lecturer Roy Zimon, Semester A 2026). One server program keeps all data;
every employee runs a console client. Server pushes live updates (stock, customers, chat
notices). Chat text itself goes directly client to client: the server only matches people
and knows who is busy (decided 2026-12-03, see `src/store/part_6_chat/CLAUDE.md`).
Data lives in text files and is loaded again when the server restarts.

The spec is a Hebrew PDF, "פרוייקט סיכום בגאווה". Ten requirements: client-server, login
(no duplicate login), admin + password policy, branch-scoped view, per-branch inventory
with live updates, chain-wide customers (one class per type: New / Returning / VIP),
reports (opened in Notepad), employee management, cross-branch 1:1 chat with a waiting
queue + design pattern + shift manager join, logs by action type.

## Project docs

Read these when you need context (they are not loaded automatically):
- `docs/plan/requirements.md`: requirements breakdown, entities, concurrency points, open questions.
- `docs/plan/team-plan.md`: full plan; find your part's section ("Part N: ...").
- `docs/plan/who-builds-what.md`: who depends on whom. TeamMember#1-#6 = Yuri, Moshe, Adi, Eliran, Tomer, Pe'er.
- `docs/spec/project-spec.pdf`: the original assignment (Hebrew). When the plan and the spec disagree, the spec wins.
Hebrew versions sit next to them as `*.he.md`.

## How to help on this project

- This is a graded course project and every member may be examined on the whole system.
  Explain what you write and why. Prefer small steps the student can follow over large
  code dumps. When asked to "just do it", still add a short explanation.
- The student must be able to defend every line. If a suggestion is not obvious, say which
  lecture it comes from.
- Stay inside your current part's package (see the nested CLAUDE.md in that folder).
  Never edit another part's package. If the task seems to need that, stop and say so.

## Use ONLY what the course taught (binding)

Lectures 01-10: simple, arrays, exceptions, files, collections, inheritance, polymorphism,
design patterns, threads, client-server. Allowed tools:

- Console: `Scanner`, `String`, `StringBuilder`, menu loops with an EXIT option (01, 02).
- Errors: try/catch/finally, custom checked exceptions (03).
- Storage: plain text files with `File`, `PrintWriter`, `Scanner`. Each entity has
  `save(PrintWriter)` and a constructor that takes a `Scanner` (04). No database.
- Collections: `Vector`, `HashMap`, `HashSet`, `LinkedList`, `Iterator`, `Collections`,
  `equals`/`hashCode` (05).
- OOP: inheritance, `protected`, `final`, abstract classes, polymorphic collections,
  `LocalDate` / `LocalDateTime` (06, 07).
- Patterns (08): Singleton, Factory, Observer, Mediator, State, Strategy, Command,
  Template, Proxy, Facade.
- Threads (09): `Thread`, `Runnable`, anonymous classes, `synchronized` methods/blocks,
  `wait`/`notify`, `join`, `Semaphore`, synchronized collections, `ExecutorService`,
  `ArrayBlockingQueue`.
- Networking (10): `ServerSocket`/`Socket`, one thread per client, text lines with
  `PrintStream.println` / `BufferedReader.readLine`, broadcast.

NOT taught, so do not use unless the team explicitly agrees and someone can explain it:
`ConcurrentHashMap`, streams and lambdas,
`var`, records, `Optional`, object serialization over sockets, databases/JDBC, JSON
libraries, Maven/Gradle dependencies, JUnit. If you must use something outside the
lectures, mark it with a `// NOT FROM LECTURES:` comment and explain it.

Prefer anonymous `Runnable` classes over lambdas, because that is what lectures 09-10 show.

## Team API (binding)

@docs/TEAM_API.md

Rules:
- Only call classes, methods, commands and files listed in the Team API. A public method
  that is not listed may change without notice.
- Never change a listed signature, command word, field order or file format on your own.
  Changes need the whole team's agreement, then the Team API doc and `docs/TEAM_API.md`
  are updated first, then the owner updates the stub the same day.
- If a task seems to need an API change, STOP and tell the student. Draft the proposal
  for the team instead of coding around the API.
- Until another part is real, call its stub. Stubs have the final signatures and return
  fixed sample data.

## Thread safety (every part)

- Any list or map two client threads can touch is used only inside `synchronized`.
- Loop over a shared `Vector` inside `synchronized (theVector) { ... }` (lecture 09).
- Never send network messages while holding a lock. Change data inside the lock,
  broadcast after it.
- Avoid locking two objects in opposite orders (dining philosophers deadlock, lecture 09).

## Code style

- Javadoc on every public class and method, written as you go.
- Exception messages are full sentences a user can read: the client prints them as is.
- User-typed text may not contain `|`, `;` or `,`. The client replaces them with a space.
- Each part tests its service with a small `main` before connecting it to the network.

## Build and run

ASSUMPTION until the team decides: plain `javac`, no build tool, sources under `src/`,
compiled to `out/`. Java version is still an open question for the lecturer.

```
javac -d out $(find src -name "*.java")
java -cp out store.part_1_server.ServerMain       # port 7000, reads data/*.txt
java -cp out store.part_1_client.ClientMain       # run several in separate terminals
```

Seed data lives in `data/` (3 branches, ~20 products, 2-3 employees per branch with a
user each, 5 customers). Everyone tests against the same IDs.

## Git workflow

- `main` always compiles and runs. Never commit straight to `main`.
- One branch per member/part: `part1-core-yuri`, `part2-auth-moshe`,
  `part3-employees-adi`, `part4-inventory-eliran`, `part5-customers-tomer`,
  `part6-chat-peer`. Work only on your own branch.
- Merge `main` into your part branch often (at least twice a week), then open a pull
  request back into `main`. Run the end-to-end demo after each merge.
- Changes to `store.common`, `docs/TEAM_API.md` or any CLAUDE.md go in their own small
  pull request that the team has agreed on, never hidden inside a feature branch.
- Before committing: the project compiles, your small `main` tests pass, and you touched
  only your own package (plus your own menu registration, if the team chose that).

## Package map

Each part's folder is `src/store/part_<n>_<name>/`, so the package is `store.part_<n>_<name>`
(Java requires the package name to match the folder). Shared code stays in `store.common`.

```
store.common             shared entities, enums, exceptions, Protocol (team OK to change)
store.part_1_server      Server, ClientHandler, RequestRouter, storage    Part 1 Yuri
store.part_1_client      ClientMain, ClientConnection, listener thread    Part 1 Yuri
store.part_2_auth        login, sessions, admin, permissions              Part 2 Moshe
store.part_3_employees   employees + reports                              Part 3 Adi
store.part_4_inventory   stock + sales                                    Part 4 Eliran
store.part_5_customers   customers + logging                              Part 5 Tomer
store.part_6_chat        chat                                             Part 6 Pe'er
```
