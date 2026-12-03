# Team API (binding)

Repo copy of the "Team API" section of the team plan doc. The doc is the source of truth;
when the team agrees on a change, update the doc and this file in the same pull request.
Every member follows this exactly. Changing anything here needs the whole team's agreement.

## Shared entities (package `store.common`)

Each entity: constructor with all fields in this order, a getter per field,
`equals`/`hashCode` on its ID, `save(PrintWriter)` and a constructor taking a `Scanner`.

| Class | Fields, in constructor order | Extra methods | Owner |
|---|---|---|---|
| Branch | int id, String name | | Part 4 |
| Product | String sku, String name, String category, double price | | Part 4 |
| StockItem | Product product, int quantity | | Part 4 |
| SaleItem | Product product, int quantity, double unitPrice | double getTotal() | Part 4 |
| Sale | int saleId, LocalDateTime time, int branchId, int employeeNumber, String customerId, Vector<SaleItem> items | double getTotal() | Part 4 |
| Role (enum) | SHIFT_MANAGER, CASHIER, SELLER | | Part 3 |
| Employee | String id, String fullName, String phone, String bankAccount, int branchId, int employeeNumber, Role role | | Part 3 |
| UserAccount | String username, String password, int employeeNumber, boolean admin | | Part 2 |
| Customer (abstract) | String id, String fullName, String phone | abstract double calculatePrice(double base), abstract String getType() → NEW / RETURNING / VIP | Part 5 |
| NewCustomer, ReturningCustomer, VipCustomer | same as Customer | | Part 5 |
| LogType (enum) | LOGIN, EMPLOYEE, CUSTOMER, SALE, CHAT | | Part 5 |
| ChatMessage | String fromName, String text, LocalDateTime time | | Part 6 |

## Shared exceptions (`store.common`)

```java
public class StoreException extends Exception {
    public StoreException(String message) { super(message); }
}
public class LoginFailedException      extends StoreException { ... }  // Part 2
public class PermissionDeniedException extends StoreException { ... }  // Part 2
public class NotFoundException         extends StoreException { ... }  // Part 1
public class InvalidInputException     extends StoreException { ... }  // Part 1
public class OutOfStockException       extends StoreException { ... }  // Part 4
```

Every message is a full sentence a user can read.

## Server plumbing (Part 1, `store.part_1_server`)

```java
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
    public String getRemoteHost();                 // this client's IP address, for direct chat (Part 6)
    public void setEmployee(Employee e);           // called only by Part 2's login
    public boolean isAdmin();
    public void setAdmin(boolean admin);           // called only by Part 2's login
    public synchronized void send(String line);    // sends one line to this client
}
public class Server {
    public static void sendToBranch(int branchId, String line);
    public static void sendToAll(String line);
}
public interface Persistable {                     // every service that owns a file
    void load();                                   // called once on server start
    void save();                                   // called after changes and on shutdown
}
```

Each part has one setup method that registers its handlers; Part 1 calls all six on start:
`AuthModule.registerAll()`, `EmployeeModule.registerAll()`, `InventoryModule.registerAll()`,
`CustomerModule.registerAll()`, `ChatModule.registerAll()`, `ReportModule.registerAll()`.

## Client plumbing (Part 1, `store.part_1_client`)

```java
public class ClientConnection {                    // Singleton
    public static ClientConnection getInstance();
    /** Sends one line and waits for the reply. Returns the text after "OK|".
     *  Throws StoreException with the server's message on "ERROR|". */
    public String request(String line) throws StoreException;
    /** Observer: called on the listener thread for every "PUSH|<type>|..." line. */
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
    public static Employee getCurrentUser();       // set after login
}
```

## Services (Singletons; the only methods other parts may call)

```java
// Part 2: store.part_2_auth
public class SessionManager {
    public synchronized boolean isOnline(int employeeNumber);
    public synchronized Vector<Employee> getOnlineInBranch(int branchId);
    public synchronized ClientHandler getHandler(int employeeNumber);   // null if offline
}
public class Permissions {
    public static void requireRole(ClientHandler c, Role... allowed) throws PermissionDeniedException;
    public static void requireAdmin(ClientHandler c) throws PermissionDeniedException;
    public static void requireLogin(ClientHandler c) throws PermissionDeniedException;
}

// Part 3: store.part_3_employees
public class EmployeeService implements Persistable {
    public synchronized Employee findByNumber(int employeeNumber) throws NotFoundException;
    public synchronized Vector<Employee> getByBranch(int branchId);
    public synchronized void add(Employee e) throws InvalidInputException;
    public synchronized void update(Employee e) throws NotFoundException, InvalidInputException;
    public synchronized void remove(int employeeNumber) throws NotFoundException;
}
public class ReportService {
    public String salesByBranch();
    public String salesByProducts(Vector<String> skus);
    public String salesByCategories(Vector<String> categories);
    public String dailyReport(int branchId, LocalDate date);
}

// Part 4: store.part_4_inventory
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

// Part 5: store.part_5_customers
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
            throws InvalidInputException;          // type = NEW | RETURNING | VIP
}
public class Logger {
    public void log(LogType type, String text);    // never blocks, never throws
    public void saveChat(String chatId, Vector<ChatMessage> messages);
}

// Part 6: store.part_6_chat
public class ChatMediator {
    /** Called by Part 2 right after a login and right before a logout or disconnect. */
    public synchronized void userOnline(Employee e);
    public synchronized void userOffline(Employee e);
}
```

## Protocol

One line of text per message. Fields split by `|` (`line.split("\\|")`). A list inside one
field: records split by `;`, values in a record by `,`. Multi-line text (reports) is one
field with lines joined by `;`. Dates `yyyy-MM-dd`, times `yyyy-MM-ddTHH:mm`. Branch and
user always come from the server-side session, never from the client. All command words
are constants in `store.common.Protocol`.

Replies: `OK|<reply>` or `ERROR|<readable message>` (Part 1 sends the error from the StoreException).

| Command (client → server) | Reply after OK\| | Who may use it | Owner |
|---|---|---|---|
| LOGIN\|username\|password | employeeNumber\|fullName\|branchId\|role\|admin | anyone | Part 2 |
| LOGOUT | bye | logged in | Part 2 |
| USER_ADD\|username\|password\|employeeNumber\|admin | created | admin | Part 2 |
| POLICY_SET\|minLength\|needDigit\|needLetter | saved | admin | Part 2 |
| EMP_ADD\|id\|fullName\|phone\|bankAccount\|branchId\|employeeNumber\|role | created | admin, shift manager | Part 3 |
| EMP_UPDATE\|id\|fullName\|phone\|bankAccount\|branchId\|employeeNumber\|role | updated | admin, shift manager | Part 3 |
| EMP_REMOVE\|employeeNumber | removed | admin | Part 3 |
| EMP_LIST\|branchId | employeeNumber,fullName,role;... | logged in | Part 3 |
| STOCK_LIST | sku,name,category,price,quantity;... | logged in | Part 4 |
| SELL\|sku\|quantity\|customerId | saleId\|total | cashier, seller, shift manager | Part 4 |
| RESTOCK\|sku\|quantity | newQuantity | shift manager | Part 4 |
| CUST_ADD\|id\|fullName\|phone\|type | created | logged in | Part 5 |
| CUST_UPDATE\|id\|fullName\|phone\|type | updated | logged in | Part 5 |
| CUST_LIST | id,fullName,phone,type;... | logged in | Part 5 |
| REPORT_BRANCH | report text | shift manager, admin | Part 3 |
| REPORT_PRODUCTS\|sku,sku,... | report text | shift manager, admin | Part 3 |
| REPORT_CATEGORIES\|cat,cat,... | report text | shift manager, admin | Part 3 |
| REPORT_DAILY\|branchId\|date | report text | shift manager, admin | Part 3 |
| CHAT_READY\|port | ready (sent once right after login: the port of this client's chat ServerSocket) | logged in | Part 6 |
| CHAT_REQUEST\|targetBranchId | CONNECTED\|chatId\|host\|port\|withName\|withBranchId or QUEUED | logged in | Part 6 |
| CHAT_LEAVE\|chatId | left (you are free again) | chat participant | Part 6 |
| CHAT_LIST | chatId,name1,name2;... (open chats in my branch) | shift manager | Part 6 |
| CHAT_JOIN\|chatId | host\|port (where to connect to join) | shift manager | Part 6 |
| CHAT_CALLBACK\|employeeNumber | same as CHAT_REQUEST | logged in | Part 6 |
| CHAT_SAVE\|chatId\|time,fromName,text;... | saved | chat participant | Part 6 |

| Push (server → client, unasked) | Meaning | Sent to | Owner |
|---|---|---|---|
| PUSH\|STOCK\|sku\|newQuantity | stock changed | everyone in that branch | Part 4 |
| PUSH\|CUSTOMER\|id,fullName,phone,type | customer added/changed | everyone | Part 5 |
| PUSH\|CHAT_START\|chatId\|withName\|withBranchId | a chat opened for you; the other side will connect to your chat port | the employee who was picked | Part 6 |
| PUSH\|CALLBACK\|employeeNumber\|fullName\|branchId | someone tried to reach you | the employee who became free | Part 6 |
| PUSH\|INFO\|text | any notice | one client | anyone |

**Chat text does not go through the server** (spec: "at the end of the connection there is no
link to the server, but it knows users X and Y are busy"). The server only matches people,
keeps the waiting queue, and knows who is busy. Each client opens its own small chat
`ServerSocket` after login and reports its port with CHAT_READY. On a match, the requester
connects straight to the other client's host and port; a joining shift manager connects the
same way. The lines between two clients are Part 6's own business (see
`src/store/part_6_chat/CLAUDE.md`), so no other part needs them.

## Data files (`data/` next to the server; only the owner reads/writes a file)

| File | One line holds | Owner |
|---|---|---|
| branches.txt | id,name | Part 4 |
| products.txt | sku,name,category,price | Part 4 |
| stock.txt | branchId,sku,quantity | Part 4 |
| sales.txt | saleId,time,branchId,employeeNumber,customerId,sku,quantity,unitPrice (one line per item) | Part 4 |
| employees.txt | id,fullName,phone,bankAccount,branchId,employeeNumber,role | Part 3 |
| users.txt | username,password,employeeNumber,admin | Part 2 |
| policy.txt | minLength,needDigit,needLetter | Part 2 |
| customers.txt | id,fullName,phone,type | Part 5 |
| logs/<LogType>.log | time,text | Part 5 |
| chats/<chatId>.txt | time,fromName,text | Part 5 (written for Part 6) |

## Stubs

By the end of week 1 each owner commits their classes with these exact signatures and fake
bodies returning fixed sample data. A stub never throws unless its signature does and needs
nothing from another part. The real class later replaces the stub file in the owner's own
package; callers' code doesn't change.
