# Final project: team plan

Dec 3, 2026 · @Pe'er Ben Moshe

## The project in plain words

We are building a management system for a chain of clothing stores. It is one server program plus a console program that every employee runs on their own computer. The server is like the head office: it keeps all the data. Each console program is like a phone line to the head office. Employees ask it for things, and the head office can also call them with news (a stock change, a new customer, a chat request).

The spec is the course PDF "פרוייקט סיכום בגאווה" (HIT, lecturer Roy Zimon, Semester A 2026). Its 10 requirements in plain words:

| # | Requirement | In plain words |
| --- | --- | --- |
| 1 | Client-server | One server, many console clients talking to it over the network at the same time |
| 2 | Login | Log in with username and password. The same user can't be logged in from two computers |
| 3 | Admin screen | An admin creates employee accounts and sets the password rules |
| 4 | Branch view | After login you see only your own branch's data, and what you see depends on your role |
| 5 | Inventory | Each branch has its own stock. You can see it, buy (restock) and sell. Everyone in that branch sees changes right away |
| 6 | Customers | One customer list for the whole chain: name, ID, phone and type (New, Returning, VIP). Each type is its own class with its own deal, and a purchase uses the deal of that customer's type |
| 7 | Reports | Sales per branch, per product and per category, and a daily report. Reports open in Notepad |
| 8 | Employees | Manage employees: name, ID, phone, bank account, branch, employee number, role (shift manager, cashier, seller) |
| 9 | Chat | Chat one-on-one with an employee at another branch. If nobody is free, you wait in a queue and get called back when someone frees up. A shift manager can join a chat. Must use a design pattern |
| 10 | Logs | Record every important action by type: employees, customers, sales, chats (with an option to save the chat text) |

On top of the 10 items, the code must be clean, object-oriented and documented, and the lecturer may ask for test files.

## Recommendations

The biggest risk with 6 people is not the code itself. It is six pieces that don't fit together at the end. Most of these tips are about avoiding that.

1. **Build with what the course taught.** The lecturer grades against the lectures and may test you on them. Every tool in this plan comes from lectures 01 to 10 (see the lecture map below). Where something comes from outside the lectures, the plan says so, and whoever uses it must be able to explain it.
2. **Agree on the shared contracts in week 1, before anyone writes features.** These are the entity classes, the message format between client and server, the file formats, and the package names. Changing them later breaks everyone.
3. **Get a thin end-to-end version running early.** Start from the broadcast server in lecture 10 (`BroadcastMultiClientServer`) and grow it. A client that logs in and lists one branch's stock, even with fake data, proves the whole pipe works.
4. **Use Git from day one.** One shared repository, one branch per part, merge into `main` at least twice a week.
5. **Build the logic without the network first.** Each part writes its service class with a small `main` that tests it, and only then connects it to the server.
6. **Treat threads seriously.** Any data two clients can touch at once needs `synchronized` (lecture 09). Each part's "watch out" note says exactly where.
7. **Ask the lecturer the open questions early** (last section). Chat depends on the answers.
8. **Everyone must understand the whole system.** The spec says you may be tested on it. Each person should be able to explain the threads, the protocol and the chat queue, not only their own part.
9. **Write Javadoc as you go,** not the night before submission.

## Worth adding

The spec doesn't ask for these, but each one is cheap and makes the project easier to build, demo or grade.

- **Seed data.** A file with 3 branches, about 20 products, a few employees per branch and a few customers, loaded on server start. Nobody wants to type data before every test.
- **Password hashing.** Store a hash (for example SHA-256), never the plain password. It is not in the lectures, so add it only if someone can explain it.
- **A README** with how to start the server and clients, and the demo usernames and passwords.
- **A demo script.** A short list of steps for the presentation: two clients in the same branch, a sale on one, the stock updating on the other, then a chat between branches.
- **A multi-client test.** A test that starts several fake clients at once and hammers the same product, to prove the locks work.
- **Clean shutdown.** When the server stops, save data and tell clients. When a client quits, the server frees its session and chat.
- **A `help` command and input checks** in every menu, so a wrong key never crashes the client.

## Lecture map

Where each lecture shows up in the project. Use it to check that the project shows off what the course taught.

| Lecture | What it teaches | Where we use it |
| --- | --- | --- |
| 01 Simple | `Scanner`, `String`, `StringBuilder`, console I/O | Every client menu; building report text (Parts 1, 3) |
| 02 Arrays | Arrays, input loops, menus with an EXIT option | Menu loops and input checks in every part |
| 03 Exceptions | `try`/`catch`/`finally`, custom exception classes | `OutOfStockException`, `LoginFailedException`, `finally` that closes sockets and frees sessions (Parts 1, 2, 4) |
| 04 Files | `File`, `PrintWriter`, `Scanner` on a file; each class has `save(PrintWriter)` and a constructor taking a `Scanner`. A database is not taught | All storage, the log files, the report .txt files (Parts 1, 3, 5) |
| 05 Collections | `Vector`, `Set`, `Map`, `Iterator`, `Collections`, `equals`/`hashCode` | Lists of employees, products, customers; maps keyed by ID (all parts) |
| 06 Inheritance | Overriding, constructors, `protected`, `final`, `LocalDate` / `LocalDateTime` | `Customer` subclasses, `Employee` roles, dates on sales and logs (Parts 3, 5) |
| 07 Polymorphism | Dynamic binding, polymorphic collections, abstract classes and methods | Abstract `Customer` with a different deal per type (requirement 6, Part 5) |
| 08 Design patterns | Singleton, Factory, Observer, Mediator, State, Strategy, Command, Facade and more | Singleton services, Observer for live updates, Mediator and State for chat, Command for the request router (Parts 1, 2, 5, 6) |
| 09 Threads | `Thread`, `Runnable`, anonymous classes, `synchronized`, `wait`/`notify`, race conditions, deadlock, `Semaphore`, synchronized collections, `ExecutorService`; the agenda also lists `Lock`+`Condition` and `ArrayBlockingQueue` | Client threads, branch locks, the chat queue, the logger thread (all parts) |
| 10 Client-Server | `Socket`/`ServerSocket`, a thread per client, broadcast to all clients, a client that sends and listens at the same time | The whole system skeleton (Part 1) |

## The six parts at a glance

Every requirement has exactly one owner. I tried to give each part a similar amount of work; Part 6 (chat) is the hardest single feature, so it has nothing else in it. Owners are numbered TeamMember#1 to #6; divide the numbers among yourselves.

| Part | Owner | Completes | What it builds | Needs from | Gives to |
| --- | --- | --- | --- | --- | --- |
| 1. Core and networking | TeamMember#1 | Req 1, storage, integration | Server, client, protocol, threads, broadcast, saving data | Nobody (goes first) | Everyone: the pipe all features use |
| 2. Login, admin, permissions | TeamMember#2 | Req 2, 3, 4, 9.g | Login, active sessions, duplicate-login block, admin screen, password rules, role-based menus | Part 1 (protocol), Part 3 (employee records) | Everyone: who is logged in, their branch and role |
| 3. Employees and reports | TeamMember#3 | Req 8, 7 | Employee management, sales reports, Notepad export | Part 4 (sales records) | Part 2 (employees to make accounts for) |
| 4. Inventory and sales | TeamMember#4 | Req 5 | Branch stock, restock, sell, live stock updates, sale records | Part 1 (broadcast), Part 5 (customer price rules) | Part 3 (sales for reports), Part 5 (purchase events) |
| 5. Customers and logs | TeamMember#5 | Req 6, 10 | Customer types and deals, customer management, the logging system | Part 1 (broadcast) | Part 4 (price rules), everyone (the logger) |
| 6. Chat | TeamMember#6 | Req 9 (all but 9.g) | Chat matching, waiting queue, callback notices, manager join, saving chats | Part 1 (push messages), Part 2 (who is online and free) | Part 5 (chat log entries) |

The dependency to watch: almost everyone waits on Part 1's protocol and Part 2's session data. That is why those two must publish their interfaces (with stubs) in week 1, so others can code against them right away.

## Shared contracts for week 1

The whole team agrees on these in one meeting, TeamMember#1 commits them, and then everyone builds in parallel. Think of them as the plug shape: once the plug is fixed, everyone can build their own appliance.

**The exact, binding version of every contract below (classes, method signatures, commands, file formats) is in the Team API section that follows. That is our API: every member must follow it, and changing it needs the whole team's agreement.**

**1. Packages.** One package per area, so people rarely edit the same files:

```
store.common            shared entities, enums, Protocol constants (changes need team OK)
store.part_1_server     Server, ClientHandler, RequestRouter, storage   (Part 1)
store.part_1_client     ClientMain, menus, listener thread              (Part 1 + each part adds its menu)
store.part_2_auth       login, sessions, admin                          (Part 2)
store.part_3_employees  employees + reports                             (Part 3)
store.part_4_inventory  stock + sales                                   (Part 4)
store.part_5_customers  customers + logging                             (Part 5)
store.part_6_chat       chat                                            (Part 6)
```

**2. The message format: one line of text per message.** This is exactly what lecture 10 does: the client sends with `PrintStream.println` and the server reads with `readLine`. We add a command word and fields split by `|`:

```
client -> server   SELL|SKU-104|2|318765432        (product, quantity, customer ID; the branch comes from the login)
server -> client   OK|Sold 2 x Blue shirt, total 170.0
server -> client   ERROR|Only 1 left in stock
server -> client   PUSH|STOCK|SKU-104|7          (sent without being asked)
server -> client   PUSH|CALLBACK|12|Dana|1    (Dana from branch 1 tried to chat with you)
```

Keep all command words as constants in one `Protocol` class, and split a line with `line.split("\\|")`. Each part adds its own commands. Lecture 10's agenda also mentions sending whole objects; text lines are simpler to debug, so this plan uses them (a team choice, not a course rule).

**3. File formats.** Storage is plain text files, as in lecture 04 (a database isn't taught). Each entity gets the two methods from that lecture: `save(PrintWriter)` writes one line, and a constructor that takes a `Scanner` reads it back in the same order. One file per entity type, for example `customers.txt`:

```
318765432,Dana Levi,0521234567,VIP
204551987,Avi Cohen,0549876543,NEW
```

**4. Entities.** Shared classes in `store.common`, each with one owner: `Branch` and `Product` (Part 4), `Employee` and `Role` (Part 3), `UserAccount` (Part 2), `Customer` and its subclasses (Part 5), `Sale` (Part 4), `ChatMessage` (Part 6), `LogEntry` and `LogType` (Part 5). Each overrides `equals` and `hashCode` on its ID, so `Vector.contains` and maps work (lecture 05).

**5. Service classes.** Each service is a Singleton (lecture 08): a private constructor and a static `getInstance()`, so the whole server shares one inventory, one customer list, and so on. Each part publishes its public methods with fake bodies in week 1, so others can call them right away. For example:

```java
public class InventoryService {
    private static InventoryService instance;
    private InventoryService() { }

    public static synchronized InventoryService getInstance() {
        if (instance == null) instance = new InventoryService();
        return instance;
    }

    public Vector<StockItem> getStock(int branchId) { ... }
    public Sale sell(int branchId, String sku, int qty, String customerId, Employee seller) throws OutOfStockException, NotFoundException { ... }
    public void restock(int branchId, String sku, int qty) throws NotFoundException, InvalidInputException { ... }
    // full list: see Team API, Services
}
```

**6. House rules.** Javadoc on every public class and method. Every list or map that two threads can touch is used inside `synchronized` (lecture 09). Anything not from the lectures is marked with a comment and explained to the team.

## Team API (binding)

> **This is our API. Every member must follow it exactly: same class names, method signatures, command words, field order and file formats. If you need to change anything in it, talk with the rest of the team first, agree on the change together, and update this section before you code it.**

This section is what lets each member work alone. Every place where one part uses another goes through the classes, methods, messages and files defined here. Until the real part exists, you call its stub (fake version), which has exactly the same signatures. When the real part is ready, it replaces the stub and nothing in your code changes.

Two rules make that work:

1. **Only call what is listed here.** If another part has a public method that is not in this section, don't use it; it may change.
2. **Never change a listed signature on your own.** Adding a new private method inside your own part is fine. Changing anything below needs the team.

### Shared entities (package `store.common`)

Every entity has a constructor with all its fields in this order, a getter for each field, `equals`/`hashCode` on its ID, `save(PrintWriter)` and a constructor that takes a `Scanner` (lecture 04). The owner writes the class in week 1; everyone else only uses it.

| Class | Fields, in constructor order | Extra methods | Owner |
| --- | --- | --- | --- |
| `Branch` | `int id, String name` |  | TeamMember#4 |
| `Product` | `String sku, String name, String category, double price` |  | TeamMember#4 |
| `StockItem` | `Product product, int quantity` |  | TeamMember#4 |
| `SaleItem` | `Product product, int quantity, double unitPrice` | `double getTotal()` | TeamMember#4 |
| `Sale` | `int saleId, LocalDateTime time, int branchId, int employeeNumber, String customerId, Vector<SaleItem> items` | `double getTotal()` | TeamMember#4 |
| `Role` (enum) | `SHIFT_MANAGER, CASHIER, SELLER` |  | TeamMember#3 |
| `Employee` | `String id, String fullName, String phone, String bankAccount, int branchId, int employeeNumber, Role role` |  | TeamMember#3 |
| `UserAccount` | `String username, String password, int employeeNumber, boolean admin` |  | TeamMember#2 |
| `Customer` (abstract) | `String id, String fullName, String phone` | `abstract double calculatePrice(double base)`, `abstract String getType()` returning `NEW`, `RETURNING` or `VIP` | TeamMember#5 |
| `NewCustomer`, `ReturningCustomer`, `VipCustomer` | same as `Customer` |  | TeamMember#5 |
| `LogType` (enum) | `LOGIN, EMPLOYEE, CUSTOMER, SALE, CHAT` |  | TeamMember#5 |
| `ChatMessage` | `String fromName, String text, LocalDateTime time` |  | TeamMember#6 |

### Shared exceptions (package `store.common`, lecture 03)

All checked exceptions extend one base class, so the server can catch them in one place and send the message to the client:

```java
public class StoreException extends Exception {
    public StoreException(String message) { super(message); }
}
public class LoginFailedException      extends StoreException { ... }  // TeamMember#2
public class PermissionDeniedException extends StoreException { ... }  // TeamMember#2
public class NotFoundException         extends StoreException { ... }  // TeamMember#1
public class InvalidInputException     extends StoreException { ... }  // TeamMember#1
public class OutOfStockException       extends StoreException { ... }  // TeamMember#4
```

The message of every exception must be a full sentence a user can read, because the client prints it as is.

### Server plumbing (TeamMember#1)

**This is our API. Follow it exactly; any change needs the team's agreement first.**

Every part plugs into the server the same way: it writes one `CommandHandler` per command word and registers it with the router (the Command pattern, lecture 08). Part 1 does the rest: reading lines, splitting fields, catching exceptions, and sending the reply.

```java
// store.part_1_server
public interface CommandHandler {
    /** fields[0] is the command word. Return the reply text WITHOUT "OK|";
     *  throw a StoreException to send "ERROR|" + its message. */
    String handle(ClientHandler client, String[] fields) throws StoreException;
}

public class RequestRouter {                       // Singleton
    public static RequestRouter getInstance();
    public void register(String command, CommandHandler handler);
}

public class ClientHandler implements Runnable {
    public Employee getEmployee();                 // null until login
    public String getRemoteHost();                 // this client's IP address, for direct chat (TeamMember#6)
    public void setEmployee(Employee e);           // called only by TeamMember#2's login
    public boolean isAdmin();
    public void setAdmin(boolean admin);           // called only by TeamMember#2's login
    public synchronized void send(String line);    // sends one line to this client
}

public class Server {
    public static void sendToBranch(int branchId, String line);
    public static void sendToAll(String line);
}

public interface Persistable {                     // every service that owns a file
    void load();                                    // called once on server start
    void save();                                    // called after changes and on shutdown
}
```

Each part has one setup method that registers its handlers, and Part 1 calls all six on start: `AuthModule.registerAll()`, `EmployeeModule.registerAll()`, `InventoryModule.registerAll()`, `CustomerModule.registerAll()`, `ChatModule.registerAll()`, `ReportModule.registerAll()`.

### Client plumbing (TeamMember#1)

**This is our API. Follow it exactly; any change needs the team's agreement first.**

Each part adds its own menu to the client without touching anyone else's code:

```java
// store.part_1_client
public class ClientConnection {                    // Singleton
    public static ClientConnection getInstance();
    /** Sends one line and waits for the reply. Returns the text after "OK|".
     *  Throws StoreException with the server's message on "ERROR|". */
    public String request(String line) throws StoreException;
    /** Observer pattern: called on the listener thread for every "PUSH|<type>|..." line. */
    public void addPushListener(String type, PushListener listener);
}

public interface PushListener {
    void onPush(String[] fields);                  // fields[0] = "PUSH", fields[1] = type
}

public interface MenuSection {
    String getTitle();                             // shown in the main menu
    boolean isAllowed(Role role, boolean admin);   // hide it from users who may not use it
    void run(Scanner in);                          // the section's own sub-menu loop
}

public class ClientMain {
    public static void registerMenu(MenuSection section);
    public static Employee getCurrentUser();        // set after login
}
```

### Services (one per part)

**This is our API. Follow it exactly; any change needs the team's agreement first.**

Every service is a Singleton (`getInstance()`), and every public method that touches shared data is `synchronized` or locks inside (lecture 09). These are the only methods other parts may call.

```java
// TeamMember#2: store.part_2_auth
public class SessionManager {
    public synchronized boolean isOnline(int employeeNumber);
    public synchronized Vector<Employee> getOnlineInBranch(int branchId);
    public synchronized ClientHandler getHandler(int employeeNumber);   // null if offline
}
public class Permissions {
    /** Throws if the logged-in user's role is not in the list. */
    public static void requireRole(ClientHandler c, Role... allowed) throws PermissionDeniedException;
    public static void requireAdmin(ClientHandler c) throws PermissionDeniedException;
    public static void requireLogin(ClientHandler c) throws PermissionDeniedException;
}

// TeamMember#3: store.part_3_employees
public class EmployeeService implements Persistable {
    public synchronized Employee findByNumber(int employeeNumber) throws NotFoundException;
    public synchronized Vector<Employee> getByBranch(int branchId);
    public synchronized void add(Employee e) throws InvalidInputException;
    public synchronized void update(Employee e) throws NotFoundException, InvalidInputException;
    public synchronized void remove(int employeeNumber) throws NotFoundException;
}

// TeamMember#4: store.part_4_inventory
public class InventoryService implements Persistable {
    public Vector<StockItem> getStock(int branchId);
    public Product findProduct(String sku) throws NotFoundException;
    public Vector<Product> getAllProducts();
    public Vector<Branch> getAllBranches();
    public Sale sell(int branchId, String sku, int quantity, String customerId, Employee seller)
            throws OutOfStockException, NotFoundException;
    public void restock(int branchId, String sku, int quantity) throws NotFoundException, InvalidInputException;
    /** A copy, safe to loop over while sales continue. */
    public Vector<Sale> getSalesCopy();
}

// TeamMember#5: store.part_5_customers
public class CustomerService implements Persistable {
    public synchronized Customer findById(String id) throws NotFoundException;
    public synchronized Vector<Customer> getAll();
    public synchronized void add(Customer c) throws InvalidInputException;   // rejects a duplicate ID
    public synchronized void update(Customer c) throws NotFoundException;
    /** Called by InventoryService after each sale; may upgrade the customer's type. */
    public synchronized void recordPurchase(String customerId, double total) throws NotFoundException;
}
public class CustomerFactory {
    public static Customer create(String type, String id, String fullName, String phone)
            throws InvalidInputException;           // type = NEW | RETURNING | VIP
}
public class Logger {
    public void log(LogType type, String text);    // never blocks, never throws
    public void saveChat(String chatId, Vector<ChatMessage> messages);
}

// TeamMember#6: store.part_6_chat
public class ChatMediator {
    /** Called by TeamMember#2 right after a login and right before a logout or disconnect. */
    public synchronized void userOnline(Employee e);
    public synchronized void userOffline(Employee e);
}

// TeamMember#3: store.part_3_employees (reports)
public class ReportService {
    public String salesByBranch();                               // the report as text
    public String salesByProducts(Vector<String> skus);
    public String salesByCategories(Vector<String> categories);
    public String dailyReport(int branchId, LocalDate date);
}
```

### Protocol commands

**This is our API. Follow it exactly; any change needs the team's agreement first.**

Format rules for every line:

- Fields are separated by `|`. A list inside one field: records separated by `;`, values inside a record by `,`.
- Text typed by a user may not contain `|`, `;` or `,`. The client replaces them with a space before sending.
- A report or any multi-line text is sent as one field, with its lines joined by `;`. The client splits it back.
- Dates are `yyyy-MM-dd`, times `yyyy-MM-ddTHH:mm` (the `toString` of `LocalDate` / `LocalDateTime`, lecture 06).
- The branch and the user always come from the logged-in session on the server, never from the client.

| Command (client to server) | Reply after `OK\|` | Who may use it | Owner |
| --- | --- | --- | --- |
| `LOGIN\|username\|password` | `employeeNumber\|fullName\|branchId\|role\|admin` | anyone | TeamMember#2 |
| `LOGOUT` | `bye` | logged in | TeamMember#2 |
| `USER_ADD\|username\|password\|employeeNumber\|admin` | `created` | admin | TeamMember#2 |
| `POLICY_SET\|minLength\|needDigit\|needLetter` | `saved` | admin | TeamMember#2 |
| `EMP_ADD\|id\|fullName\|phone\|bankAccount\|branchId\|employeeNumber\|role` | `created` | admin, shift manager | TeamMember#3 |
| `EMP_UPDATE\|id\|fullName\|phone\|bankAccount\|branchId\|employeeNumber\|role` | `updated` | admin, shift manager | TeamMember#3 |
| `EMP_REMOVE\|employeeNumber` | `removed` | admin | TeamMember#3 |
| `EMP_LIST\|branchId` | `employeeNumber,fullName,role;...` | logged in | TeamMember#3 |
| `STOCK_LIST` | `sku,name,category,price,quantity;...` | logged in | TeamMember#4 |
| `SELL\|sku\|quantity\|customerId` | `saleId\|total` | cashier, seller, shift manager | TeamMember#4 |
| `RESTOCK\|sku\|quantity` | `newQuantity` | shift manager | TeamMember#4 |
| `CUST_ADD\|id\|fullName\|phone\|type` | `created` | logged in | TeamMember#5 |
| `CUST_UPDATE\|id\|fullName\|phone\|type` | `updated` | logged in | TeamMember#5 |
| `CUST_LIST` | `id,fullName,phone,type;...` | logged in | TeamMember#5 |
| `REPORT_BRANCH` | report text | shift manager, admin | TeamMember#3 |
| `REPORT_PRODUCTS\|sku,sku,...` | report text | shift manager, admin | TeamMember#3 |
| `REPORT_CATEGORIES\|cat,cat,...` | report text | shift manager, admin | TeamMember#3 |
| `REPORT_DAILY\|branchId\|date` | report text | shift manager, admin | TeamMember#3 |
| `CHAT_READY\|port` | `ready` (sent once after login: the port of this client's chat ServerSocket) | logged in | TeamMember#6 |
| `CHAT_REQUEST\|targetBranchId` | `CONNECTED\|chatId\|host\|port\|withName\|withBranchId` or `QUEUED` | logged in | TeamMember#6 |
| `CHAT_LEAVE\|chatId` | `left` (you are free again) | chat participant | TeamMember#6 |
| `CHAT_LIST` | `chatId,name1,name2;...` (open chats in my branch) | shift manager | TeamMember#6 |
| `CHAT_JOIN\|chatId` | `host\|port` (where to connect to join) | shift manager | TeamMember#6 |
| `CHAT_CALLBACK\|employeeNumber` | same as `CHAT_REQUEST` | logged in | TeamMember#6 |
| `CHAT_SAVE\|chatId\|time,fromName,text;...` | `saved` | chat participant | TeamMember#6 |

An error reply is always `ERROR|<readable message>`, sent by Part 1 from the `StoreException`.

| Push (server to client, unasked) | Meaning | Sent to | Owner |
| --- | --- | --- | --- |
| `PUSH\|STOCK\|sku\|newQuantity` | stock changed | everyone in that branch | TeamMember#4 |
| `PUSH\|CUSTOMER\|id,fullName,phone,type` | customer added or changed | everyone | TeamMember#5 |
| `PUSH\|CHAT_START\|chatId\|withName\|withBranchId` | a chat opened for you; the other side will connect to your chat port | the employee who was picked | TeamMember#6 |
| `PUSH\|CALLBACK\|employeeNumber\|fullName\|branchId` | someone tried to reach you | the employee who became free | TeamMember#6 |
| `PUSH\|INFO\|text` | any notice to show | one client | anyone |

**Chat text does not go through the server** (decided 2026-12-03). The spec says that at the end of the connection there is no link to the server, but it knows users X and Y are busy. So the server only matches people, keeps the waiting queue and knows who is busy. Each client opens its own small chat `ServerSocket` after login and reports its port with `CHAT_READY`. On a match, the requester connects straight to the other client's host and port; a joining shift manager connects the same way. The lines between two clients belong to TeamMember#6 alone, so no other part needs them.

### Data files

**This is our API. Follow it exactly; any change needs the team's agreement first.**

All files live in a `data` folder next to the server. One record per line, values separated by `,`, in the order below. Only the owner reads or writes a file; everyone else goes through the owner's service.

| File | One line holds | Owner |
| --- | --- | --- |
| `branches.txt` | `id,name` | TeamMember#4 |
| `products.txt` | `sku,name,category,price` | TeamMember#4 |
| `stock.txt` | `branchId,sku,quantity` | TeamMember#4 |
| `sales.txt` | `saleId,time,branchId,employeeNumber,customerId,sku,quantity,unitPrice` (one line per sale item) | TeamMember#4 |
| `employees.txt` | `id,fullName,phone,bankAccount,branchId,employeeNumber,role` | TeamMember#3 |
| `users.txt` | `username,password,employeeNumber,admin` | TeamMember#2 |
| `policy.txt` | `minLength,needDigit,needLetter` | TeamMember#2 |
| `customers.txt` | `id,fullName,phone,type` | TeamMember#5 |
| `logs/<LogType>.log` | `time,text` | TeamMember#5 |
| `chats/<chatId>.txt` | `time,fromName,text` | TeamMember#5 (written for TeamMember#6) |

The seed data that everyone tests with (3 branches, about 20 products, 2 to 3 employees per branch with a user each, 5 customers) is committed in week 1 by the file owners, so every member's tests use the same IDs.

### Stubs: how to work before the other parts exist

**This is our API. Follow it exactly; any change needs the team's agreement first.**

By the end of week 1, each owner commits their classes from this section with the exact signatures above and fake bodies that return fixed sample data. A stub never throws unless its signature does, and it needs nothing from any other part. For example, TeamMember#5's first commit:

```java
/** STUB: returns fixed data until the real version is merged. Signatures are final. */
public class CustomerService implements Persistable {
    private static CustomerService instance;
    private CustomerService() { }
    public static synchronized CustomerService getInstance() {
        if (instance == null) instance = new CustomerService();
        return instance;
    }

    public synchronized Customer findById(String id) throws NotFoundException {
        return new NewCustomer(id, "Test Customer", "0500000000");
    }
    public synchronized Vector<Customer> getAll() { return new Vector<>(); }
    public synchronized void add(Customer c) throws InvalidInputException { }
    public synchronized void update(Customer c) throws NotFoundException { }
    public synchronized void recordPurchase(String customerId, double total) throws NotFoundException { }
    public void load() { }
    public void save() { }
}
```

Now TeamMember#4 can finish selling without waiting: the sale calls `findById` and `calculatePrice`, and the stub answers. When the real `CustomerService` is merged, it replaces the stub file and TeamMember#4's code doesn't change at all.

### How the parts plug together at the end

1. Each member merges their real classes over their own stubs, in their own package. Nobody edits another member's package.
2. Part 1's `Server` calls the six `registerAll()` methods and `load()` on every `Persistable`. The client calls each part's menu registration.
3. Run the end-to-end demo. If something doesn't fit, the fix is in whichever side broke this API, not in a new shortcut between two parts.

### Changing the API

If you find you need a new method, a new field or a new command:

1. Tell the team (group chat or meeting) what you want to change and why, before writing code that depends on it.
2. Agree on it together, with the owner of that part.
3. Update this section of the doc first, then the owner updates the stub the same day, then everyone codes against it.

## Part 1: Core server, client and networking (TeamMember#1)

**Completes:** requirement 1 (client-server), data storage, and final integration. This part is the road everyone else drives on, so it goes first.

> **Team API for this part. This is our API; follow it exactly, or talk with the team before changing it.** Provides: `CommandHandler`, `RequestRouter`, `ClientHandler`, `Server.sendToBranch` / `sendToAll`, `Persistable`, `ClientConnection`, `PushListener`, `MenuSection`, `ClientMain`, `NotFoundException`, `InvalidInputException`. Uses: each part's `registerAll()` and `Persistable` services. Work alone by testing with one fake command (for example `PING` returning `pong`) until the other parts register theirs.

**Lectures to study first:** 10 Client-Server (the whole thing), 09 Threads (slides on `Runnable`, anonymous classes, synchronized collections), 04 Files, 08 Design patterns (Command, Observer).

**Work approach, in order:**

1. Start from lecture 10's `BroadcastMultiClientServer`: a `ServerSocket` on port 7000, and for each `accept()` a `new Thread(new Runnable() {...})` that serves that client. Get it running unchanged first.
2. Turn lecture 10's `SocketData` helper into a `ClientHandler` class that also remembers the logged-in `Employee` and branch.
3. Add the `Protocol` constants and a `RequestRouter` that maps each command word to an object that handles it. This is the Command pattern from lecture 08 (its calculator example maps each operator to an object). Other parts register their commands here.
4. Client: lecture 10's `SimpleClient` waits for one reply after every line, so it can't receive a chat message while you sit in a menu. Lecture 10 lists the fix: a client that sends and listens at the same time. Add a listener thread that reads every line from the server. Lines starting with `PUSH|` are printed at once; other lines are replies, handed to the menu thread through an `ArrayBlockingQueue` (lecture 09 agenda) or `wait`/`notify` (lecture 09).
5. Broadcast with filters: `sendToBranch(branchId, line)` and `sendToAll(line)`, built on lecture 10's `sendBroadcastMessage`. This is the Observer pattern from lecture 08: the server is the subject, the connected clients are the observers.
6. Storage: a `DataStore` that loads every `.txt` file on start with `Scanner` and saves with `PrintWriter` (lecture 04). Add the seed data files.
7. From week 3, merge branches into `main` and run the end-to-end demo often.

**Example:** lecture 10's broadcast, made safe for many threads. Lecture 09 (synchronized collections) says that looping over a shared collection must happen inside a `synchronized` block, even for a `Vector`, or another thread adding a client mid-loop throws an exception.

```java
static Vector<ClientHandler> allConnections = new Vector<>();

public static void sendToBranch(int branchId, String line) {
    synchronized (allConnections) {
        for (ClientHandler ch : allConnections) {
            if (ch.getBranchId() == branchId) {
                ch.send(line);
            }
        }
    }
}
```

**Watch out for:** two threads writing to one client at the same moment (a reply and a push together) can mix their text. Make `ClientHandler.send()` a `synchronized` method. And remove the handler from `allConnections` in a `finally` block when the client disconnects (lecture 03).

**Done when:** two clients connect at once, each gets replies, and a push from one reaches the other while it sits in a menu.

## Part 2: Login, admin and permissions (TeamMember#2)

**Completes:** requirements 2 (login), 3 (admin screen and password policy), 4 (branch-scoped view) and 9.g (no double connection from two computers). This part decides who you are and what you're allowed to see.

> **Team API for this part. This is our API; follow it exactly, or talk with the team before changing it.** Provides: `UserAccount`, `SessionManager`, `Permissions`, `LoginFailedException`, `PermissionDeniedException`, the commands `LOGIN`, `LOGOUT`, `USER_ADD`, `POLICY_SET`, and the files `users.txt`, `policy.txt`. Uses: `EmployeeService.findByNumber` (TeamMember#3), `ChatMediator.userOnline` / `userOffline` (TeamMember#6), `Logger.log` (TeamMember#5), and Part 1's plumbing. Work alone against their stubs.

**Lectures to study first:** 01 Simple (String methods), 03 Exceptions (custom exceptions), 05 Collections (`Map`), 09 Threads (`synchronized`), 08 Design patterns (Singleton, Proxy).

**Work approach, in order:**

1. `UserAccount` (username, password, linked employee number, `isAdmin`) with `save(PrintWriter)` and a `Scanner` constructor for `users.txt` (lecture 04).
2. `PasswordPolicy`: configurable rules such as minimum length 8, at least one digit and one letter. Check them with a loop over `charAt` and `Character.isDigit` (lecture 01). Test it with a small `main` first; it is the easiest piece to test.
3. `SessionManager` (a Singleton, lecture 08): a `HashMap` from username to `ClientHandler`, used only inside `synchronized` methods so two logins can't race (lecture 09).
4. Login command: check the password, register the session, and reply with the employee's branch and role. Throw a custom `LoginFailedException` with a clear message for each failure (lecture 03). Logout and disconnect remove the session.
5. Admin menu: create, edit and disable accounts, and change the policy.
6. Role-based access: the client shows only the actions this role may use, and the server checks the role again on every command. A clean way is the Proxy pattern from lecture 08: a proxy in front of each service that checks the role, then calls the real service.
7. Give Part 6 a method that says whether a user is online.

**Example:** blocking a double login. Because the method is `synchronized`, the check and the insert happen as one step, so two logins at the same moment can't both pass the check.

```java
private final HashMap<String, ClientHandler> active = new HashMap<>();

public synchronized void login(String user, ClientHandler handler) throws LoginFailedException {
    if (active.containsKey(user)) {
        throw new LoginFailedException("User " + user + " is already connected from another computer");
    }
    active.put(user, handler);
}

public synchronized void logout(String user) {
    active.remove(user);
}
```

**Watch out for:** a client that crashes without logging out. Part 1's handler must call `logout` in a `finally` block (lecture 03), or the user is locked out until the server restarts. Storing a hash instead of the plain password is good practice but not in the lectures; add it only if the team can explain it.

**Done when:** a second login of the same user from another client is refused, a weak password is rejected, and a cashier sees a different menu from a shift manager.

## Part 3: Employees and reports (TeamMember#3)

**Completes:** requirements 8 (employee management) and 7 (reports, including the daily report and opening it in Notepad).

> **Team API for this part. This is our API; follow it exactly, or talk with the team before changing it.** Provides: `Employee`, `Role`, `EmployeeService`, `ReportService`, the commands `EMP_*` and `REPORT_*`, and the file `employees.txt`. Uses: `InventoryService.getSalesCopy`, `getAllProducts`, `getAllBranches` (TeamMember#4), `Permissions` (TeamMember#2), `Logger.log` (TeamMember#5), and Part 1's plumbing. Work alone against their stubs.

**Lectures to study first:** 06 Inheritance (its `Employee` example and `LocalDate`), 05 Collections (`Map`), 01 Simple (`StringBuilder`), 04 Files (`PrintWriter`), 08 Design patterns (Template).

**Work approach, in order:**

1. `Employee` with every field the spec lists: full name, ID, phone, bank account number, branch, employee number, role. Lecture 06 already builds an `Employee` hierarchy with a `calcBonus` per type; if roles need different behavior (for example a shift manager may join chats), make `ShiftManager`, `Cashier` and `Seller` subclasses the same way. If they only differ by a label, a `Role` enum is enough.
2. `EmployeeService` (Singleton): add, edit, remove, list by branch, find by number, stored in a `Vector` and saved to `employees.txt` (lectures 04, 05). Validate input: ID is 9 digits, phone is 10 digits. Test with a small `main`.
3. Employee menu on the client. Agree with TeamMember#2 who may use it (probably admin and shift managers).
4. Start reports with TeamMember#4's fake `Sale` list, so you don't wait for the real one. Reports: total sales per branch; sales for chosen products; sales for chosen categories; a daily report for a date and branch (use `LocalDate` from lecture 06).
5. Make every report follow the same steps with the Template pattern from lecture 08: an abstract `Report` with a fixed `generate()` that calls `header()`, `body()` and `footer()`, and one subclass per report type that fills in `body()`.
6. Write the report text with `StringBuilder` (lecture 01) and save it with `PrintWriter` (lecture 04), then open it in Notepad.
7. If the lecturer wants the "privacy" note in the spec handled, hide employee-level numbers from regular employees here.

**Example:** sales per category, summed with a `HashMap` (lecture 05).

```java
HashMap<String, Double> byCategory = new HashMap<>();
for (Sale sale : sales) {
    for (SaleItem item : sale.getItems()) {
        String cat = item.getProduct().getCategory();
        double sumSoFar = byCategory.getOrDefault(cat, 0.0);
        byCategory.put(cat, sumSoFar + item.getTotal());
    }
}
```

Saving and opening the file. Lecture 04 writes files with `PrintWriter` and shows the result in Notepad. Opening Notepad from code (the last line) is not in the lectures, and works on Windows only.

```java
File file = new File("reports/daily-branch1-2026-12-03.txt");
PrintWriter out = new PrintWriter(file);
out.print(reportText);
out.close();                                          // lecture 04: data is saved only after close
new ProcessBuilder("notepad.exe", file.getPath()).start();
```

**Watch out for:** reading the sales list while TeamMember#4's code adds to it. Ask TeamMember#4 for a method that returns a copy made inside `synchronized`, and report from the copy.

**Done when:** you can add an employee from one client and see them from another, and each of the 4 reports opens in Notepad with correct numbers from the seed data.

## Part 4: Inventory and sales (TeamMember#4)

**Completes:** requirement 5 (branch inventory: show, buy, sell, live updates) and the sale records that reports depend on.

> **Team API for this part. This is our API; follow it exactly, or talk with the team before changing it.** Provides: `Branch`, `Product`, `StockItem`, `Sale`, `SaleItem`, `InventoryService`, `OutOfStockException`, the commands `STOCK_LIST`, `SELL`, `RESTOCK`, the push `PUSH|STOCK`, and the files `branches.txt`, `products.txt`, `stock.txt`, `sales.txt`. Uses: `CustomerService.findById` and `recordPurchase`, `Customer.calculatePrice`, `Logger.log` (TeamMember#5), `Permissions` (TeamMember#2), and Part 1's plumbing. Work alone against their stubs.

**Lectures to study first:** 09 Threads (the race-condition slides, `synchronized`, `join`), 03 Exceptions (custom exceptions), 05 Collections, 04 Files.

**Work approach, in order:**

1. `Branch`, `Product` (SKU, name, category, price) and `StockItem` (product and quantity per branch), each with `save(PrintWriter)` and a `Scanner` constructor (lecture 04). Add products to the seed data.
2. `InventoryService` (Singleton) with `getStock`, `restock` (the spec's "buy") and `sell`. Test with a small `main` before touching the network.
3. `Sale` and `SaleItem` (date with `LocalDateTime` from lecture 06, branch, employee, customer, items, total). Every sale creates one. Give TeamMember#3 a fake `getSales()` in week 1.
4. For the price, call TeamMember#5's customer class: `customer.calculatePrice(basePrice)`. Thanks to polymorphism (lecture 07) you don't care which type of customer it is. Use a fake that returns the base price until TeamMember#5's is ready.
5. Make it thread-safe with one lock per branch (below).
6. After every change, call Part 1's `sendToBranch(branchId, "PUSH|STOCK|...")` so everyone in that branch sees it right away.
7. Log each sale and restock through TeamMember#5's logger.

**Example:** lecture 09 shows a race condition, where two threads change the same value and one overwrites the other. Here it means two cashiers selling the last shirt at the same moment: both check "quantity is 1", both sell, and stock goes to -1. A `synchronized` block on the branch's stock object makes the check and the change one step, and branches don't block each other.

```java
public Sale sell(int branchId, String sku, int qty, String customerId, Employee seller)
        throws OutOfStockException, NotFoundException {
    BranchStock stock = getBranchStock(branchId);
    synchronized (stock) {
        int have = stock.getQuantity(sku);
        if (have < qty) {
            throw new OutOfStockException(sku, have);   // custom exception, lecture 03
        }
        stock.setQuantity(sku, have - qty);
    }
    Sale sale = createSale(branchId, sku, qty, customerId, seller)   // prices via CustomerService.findById(customerId).calculatePrice(...);
    Server.sendToBranch(branchId, "PUSH|STOCK|" + sku + "|" + stock.getQuantity(sku));
    return sale;
}
```

**Watch out for:** sending network messages while holding the lock makes everyone wait on a slow client. Change the data inside the lock, then broadcast after it, as above.

**Done when:** two clients in the same branch see each other's sales instantly, a client in another branch doesn't, and a test that starts 10 `Thread`s buying the same item (then waits for them with `join`, lecture 09) never goes below zero.

## Part 5: Customers and logs (TeamMember#5)

**Completes:** requirements 6 (chain-wide customers with a class per type) and 10 (the logging system).

> **Team API for this part. This is our API; follow it exactly, or talk with the team before changing it.** Provides: `Customer` and its three subclasses, `CustomerFactory`, `CustomerService`, `LogType`, `Logger`, the commands `CUST_*`, the push `PUSH|CUSTOMER`, and the files `customers.txt`, `logs/`, `chats/`. Uses: `Permissions` (TeamMember#2) and Part 1's plumbing. Nearly everyone calls your `Logger` and `CustomerService`, so commit their stubs first, on day one if you can.

**Lectures to study first:** 07 Polymorphism (abstract classes, polymorphic collections), 06 Inheritance, 08 Design patterns (Factory Method, Singleton, Strategy), 09 Threads (`wait`/`notify`), 04 Files.

**Work approach, in order:**

1. Abstract `Customer` (full name, ID, phone) with an abstract method `calculatePrice(double base)`. Three subclasses: `NewCustomer`, `ReturningCustomer`, `VipCustomer`, each with its own deal. This is the heart of requirement 6 and exactly lecture 07: abstract methods, dynamic binding, and one `Vector<Customer>` holding all three types.
2. Until the lecturer gives real rules, use placeholder deals (marked as placeholders), for example: New gets 5% off the first purchase, Returning 10%, VIP 15%.
3. A `CustomerFactory` (Factory Method, lecture 08) that builds the right subclass from the type word in `customers.txt`, so loading doesn't need an `if` in every place.
4. `CustomerService` (Singleton): add, edit, find by ID, list, and optionally upgrade a type (New to Returning after the first purchase). Keep customers in a `HashMap` keyed by ID, used only inside `synchronized` methods.
5. Every customer change goes to all connected clients with `sendToAll("PUSH|CUSTOMER|...")`, because the list is chain-wide.
6. Logger (Singleton): a `LogType` enum (EMPLOYEE, CUSTOMER, SALE, CHAT), a `LogEntry`, and one background thread that writes entries to a file per type with `PrintWriter` (lecture 04). Everyone calls `Logger.getInstance().log(type, text)`.
7. Give TeamMember#6 a way to save a chat's full text when the user chooses to. The client sends the text with CHAT\_SAVE, because chat text never passes through the server otherwise.

**Example 1:** a customer type, overriding the abstract method (lecture 07).

```java
public class VipCustomer extends Customer {
    public VipCustomer(String id, String name, String phone) {
        super(id, name, phone);           // constructor chaining, lecture 06
    }

    @Override
    public double calculatePrice(double base) {
        return base * 0.85;               // placeholder deal until the lecturer confirms
    }
}
```

**Example 2:** the logger as producer and consumer. Any thread drops an entry in the queue and goes on at once; one writer thread takes entries out and writes them, so two threads never write a file together. `ArrayBlockingQueue` is in lecture 09's agenda; the same idea can be built by hand with `wait`/`notify` from that lecture.

```java
private final ArrayBlockingQueue<LogEntry> queue = new ArrayBlockingQueue<>(1000);

public void log(LogType type, String text) {
    queue.offer(new LogEntry(type, text, LocalDateTime.now()));
}

// started once with: new Thread(new Runnable() { public void run() { writerLoop(); } }).start();
private void writerLoop() {
    while (true) {
        try {
            LogEntry e = queue.take();    // waits until there is something to write
            appendToFile(e);
        } catch (InterruptedException ex) {
            return;                       // stop when the server shuts down (lecture 09: interrupt)
        }
    }
}
```

**Watch out for:** two branches adding the same customer ID at once. Do the "does it exist?" check and the `put` inside one `synchronized` method, and reject the second.

**Done when:** each customer type gives a different price for the same item, a customer added in one branch appears for everyone, and the log files show every action type.

## Part 6: Chat (TeamMember#6)

**Completes:** requirement 9 (9.a to 9.f): cross-branch chat, the waiting queue, the callback notice, and a shift manager joining. 9.g (no chat from two computers) comes free with TeamMember#2's login block. This is the hardest feature, so it gets a whole part.

**Decided 2026-12-03: chat text goes directly between the two clients.** The spec says that at the end of the connection there is no link to the server, but it knows users X and Y are busy. Think of a switchboard: the operator (the server) connects your call and sees that both lines are busy, but doesn't listen in. So the server matches people, keeps the waiting queue and tracks who is busy. Once matched, the two clients talk over their own socket. Each client opens a small chat `ServerSocket` after login (lecture 10) and reports its port with `CHAT_READY`; the requester gets the other side's host and port and connects there.

> **Team API for this part. This is our API; follow it exactly, or talk with the team before changing it.** Provides: `ChatMessage`, `ChatMediator` (including `userOnline` / `userOffline` for TeamMember#2), the commands `CHAT_*`, and the pushes `PUSH|CHAT_START`, `PUSH|CALLBACK`. Uses: `SessionManager.getOnlineInBranch`, `getHandler` and `Permissions` (TeamMember#2), `Logger.log` and `saveChat` (TeamMember#5), and Part 1's plumbing, including `ClientHandler.getRemoteHost`. Work alone against their stubs: a fake `getOnlineInBranch` that returns two test employees is enough to build the whole queue.

Think of it like a call center. You call another branch. If an agent is free, you're connected. If not, your name goes on a list, and the first agent to hang up sees "Dana from Branch 1 tried to reach you" and can call back.

**Lectures to study first:** 08 Design patterns (Mediator, Observer, State), 09 Threads (`synchronized`, `wait`/`notify`, deadlock), 10 Client-Server (broadcast), 05 Collections.

**The design pattern requirement (9.f).** Lecture 08 gives a direct fit, and you can name all three in the presentation:

- **Mediator:** lecture 08 describes a mediator that every object registers with and talks through, never to each other directly. Here the server's `ChatMediator` is the only one that decides who talks with whom: employees ask it, and it matches them and hands out the address. On the client, the hosting side's `ChatRoom` is a second, small mediator that forwards each message to everyone connected to it, which is how a joining manager sees both sides.
- **Observer:** waiting employees are observers; when someone in the target branch becomes free, the subject notifies them.
- **State:** each online employee is in a FREE or IN\_CHAT state, and what a chat request does depends on that state.

**Work approach, in order:**

1. Server: a FREE / IN\_CHAT state for every online employee, plus their chat host and port (from `CHAT_READY` and `ClientHandler.getRemoteHost`). Ask TeamMember#2's `SessionManager` who is online in a branch.
2. Client: a chat `ServerSocket` on its own thread that accepts direct connections (lecture 10), a reader thread per connection, and a `ChatRoom` on the hosting side that forwards each line to the others. Test it first with two clients and a hard-coded host and port, without the server.
3. Open a chat: look for a FREE employee in the target branch. If found, mark both IN\_CHAT, push `CHAT_START` to the one picked, and reply to the requester with their host and port. The requester connects directly.
4. If none is free, add a `ChatRequest` to that branch's waiting queue (a `LinkedList` used as a FIFO queue, lecture 05).
5. When an employee becomes FREE (they send `CHAT_LEAVE`, disconnect, or log in), check their branch's queue and push a notice to them. They accept and call the requester back.
6. Manager join: a shift manager picks an open chat in their branch, gets the host's address from the server, and connects there as a third participant.
7. Chat mode on the client: while chatting, incoming lines print freely and `/exit` leaves. This avoids chat text printing over a menu.
8. Log each chat (who, when, how long) through TeamMember#5's logger; the server knows this without seeing the text. To save the full text, the client sends it once with `CHAT_SAVE`.

**Example:** the core matching logic. Both methods are `synchronized` on the mediator, so a request and a "became free" event can never interleave (lecture 09).

```java
private final HashMap<Integer, LinkedList<ChatRequest>> waiting = new HashMap<>();

public synchronized void requestChat(Employee from, int targetBranch) {
    for (Employee e : SessionManager.getInstance().getOnlineInBranch(targetBranch)) {
        if (states.get(e) == State.FREE) {
            startSession(from, e);
            return;
        }
    }
    if (!waiting.containsKey(targetBranch)) {
        waiting.put(targetBranch, new LinkedList<>());
    }
    waiting.get(targetBranch).addLast(new ChatRequest(from, LocalDateTime.now()));
    send(from, "PUSH|INFO|No one is free. You'll be notified.");
}

public synchronized void becameFree(Employee e) {
    states.put(e, State.FREE);
    LinkedList<ChatRequest> queue = waiting.get(e.getBranchId());
    if (queue != null && !queue.isEmpty()) {
        ChatRequest next = queue.removeFirst();
        send(e, "PUSH|CALLBACK|" + next.getFrom().getName() + " tried to reach you");
    }
}
```

**Watch out for:** a partner whose program crashes mid-chat. Your `readLine()` returns null: show that they left and send `CHAT_LEAVE`, so the server sets you FREE and checks the queue. The server also hears `userOffline` for the one who crashed. Also avoid locking two objects in opposite orders (the dining philosophers deadlock in lecture 09); one lock on the mediator keeps it simple.

**Done when:** two clients in different branches chat directly while the server shows both as busy; a third request waits in the queue and gets the callback notice when a chat ends; a manager can join; and the chat appears in the log.

## Schedule

The spec gives no deadline, so this assumes about 6 weeks. Stretch or squeeze the phases to fit the real date.

1. **Week 1: contracts.** Team meeting to agree on packages, `Request`/`Response`, entities and service interfaces. TeamMember#1 sets up the Git repo. Everyone publishes stubs. Send the lecturer the open questions.
2. **Week 2: skeleton.** TeamMember#1's server and client run end to end with TeamMember#2's login. Everyone else builds their service logic with unit tests, no network yet.
3. **Weeks 3 and 4: features.** Each part connects its service to the server and adds its client menu. Merge into `main` at least twice a week and run the demo after each merge.
4. **Week 5: integration and hardening.** Replace every stub with the real thing. Run the multi-client test, handle disconnects, fix bugs.
5. **Week 6: polish.** Javadoc, README, seed data, a rehearsed demo, and a walkthrough where each person explains their part to the others.

## Questions for the lecturer

The spec leaves these open. The part in brackets is who it affects most. Tick them off as you get answers.

- [x] Is a console app what you expect? The spec doesn't say it. (everyone)

  Answered 2026-12-03: yes, the whole project is a console app.
- [x] Lecture 04 says databases aren't taught, so we plan on text files. Is that fine, and must data survive a restart? (Part 1)

  Answered 2026-12-03: data is stored in files. Surviving a restart wasn't required, but it's cheap here (every service loads its file on start), so we do it.
- [x] What does "at the end of the connection there is no link to the server, but it knows X and Y are busy" mean? Should the chat be peer-to-peer once matched? (Part 6)

  Answered 2026-12-03: the chat between X and Y does not flow through the server, but the server knows they are connected. Part 6 and the Team API were updated for this.
- [ ] We plan Mediator, Observer and State from lecture 08 for the chat. Is that what you expect? (Part 6)
- [ ] Does a chat request go to a branch, with any free employee there answering? Is "free" the same as "not in a chat"? (Part 6)
- [ ] Can a shift manager join any chat in their branch, and does the other side see them join? (Part 6)
- [ ] What are the actual deals for New, Returning and VIP customers? Does a customer move up a type automatically? (Part 5)
- [ ] Is "buy" restocking from a supplier? Does every sale need a registered customer? (Part 4)
- [ ] Sales statistics "with a bit of privacy for employees": what should be hidden, and from whom? (Part 3)
- [ ] Is writing a .txt file and opening it with notepad.exe fine? Daily reports only, or date ranges too? (Part 3)
- [ ] Which password rules? Is the admin also an employee? On a double login, refuse the new one or kick the old one? (Part 2)
- [ ] Should cashier, seller and shift manager have different permissions? (Part 2)
- [ ] Tests: JUnit? Which parts must be tested? (everyone)
- [ ] Which Java version? May we use anything outside the lectures (for example opening Notepad from code)? (everyone)
- [ ] Deadline, submission format, and is the exam on the project individual? (everyone)
