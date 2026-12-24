package store.part_5_customers;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.Vector;

import store.common.Customer;
import store.common.InvalidInputException;
import store.common.LogType;
import store.common.NotFoundException;
import store.common.ReturningCustomer;
import store.part_1_server.Persistable;

/**
 * Keeps all the chain's customers (requirement 6). Customers are chain-wide: every
 * branch sees the same list. Singleton (lecture 08): use {@code CustomerService.getInstance()}.
 * <p>
 * Storage: a TreeMap from ID to Customer (lecture 05). Finding by ID is fast, an ID can
 * appear only once, and a TreeMap keeps its keys sorted, so the list and the file are
 * always in ID order. The map is used only inside synchronized methods (lecture 09),
 * because many client threads call this service at the same time.
 * <p>
 * Every change is written to data/customers.txt at once (lecture 04), one line per
 * customer: id,fullName,phone,type. This class does not send network messages while
 * holding its lock: CustomerModule pushes after add/update return, and an upgrade in
 * recordPurchase is pushed from a separate thread (see pushLater).
 * <p>
 * Owner: TeamMember#5. Public methods are fixed by the Team API.
 */
public class CustomerService implements Persistable {
    private static CustomerService instance = new CustomerService("data/customers.txt");

    private final TreeMap<String, Customer> customers = new TreeMap<String, Customer>();
    private final String fileName;

    /**
     * Package-private, not private: the Singleton uses data/customers.txt, and
     * CustomerServiceTest makes its own instance on a test file so the real data stays safe.
     *
     * @param fileName the file to load from and save to
     */
    CustomerService(String fileName) {
        this.fileName = fileName;
    }

    /** @return the one CustomerService of the server */
    public static CustomerService getInstance() {
        return instance;
    }

    /**
     * Finds a customer by ID.
     *
     * @param id the customer's ID
     * @return the customer
     * @throws NotFoundException if no customer has this ID
     */
    public synchronized Customer findById(String id) throws NotFoundException {
        Customer c = customers.get(id);
        if (c == null) {
            throw new NotFoundException("No customer with ID " + id + ".");
        }
        return c;
    }

    /**
     * Returns all customers, sorted by ID. The Vector is a new copy, so the caller can
     * loop over it while other threads add customers.
     *
     * @return a new Vector with all customers
     */
    public synchronized Vector<Customer> getAll() {
        return new Vector<Customer>(customers.values());
    }

    /**
     * Adds a new customer. The "does this ID exist?" check and the put are in the same
     * synchronized method, so two branches adding the same ID at once cannot both succeed.
     *
     * @param c the customer
     * @throws InvalidInputException if a detail is not valid or the ID already exists
     */
    public synchronized void add(Customer c) throws InvalidInputException {
        if (c == null) {
            throw new InvalidInputException("Customer details are missing.");
        }
        CustomerFactory.check(c.getId(), c.getFullName(), c.getPhone());
        if (customers.containsKey(c.getId())) {
            throw new InvalidInputException("A customer with ID " + c.getId() + " already exists.");
        }
        customers.put(c.getId(), c);
        save();
        Logger.getInstance().log(LogType.CUSTOMER, "Customer added: " + c.getId() + " "
                + c.getFullName() + " (" + c.getType() + ")");
    }

    /**
     * Replaces a customer's details. The new object may be of another subclass, which is
     * how a customer changes type: Customer has no setters, so we swap the whole object.
     * Details are checked before this is called, by CustomerFactory.create.
     *
     * @param c the customer with the new details (same ID)
     * @throws NotFoundException if no customer has this ID
     */
    public synchronized void update(Customer c) throws NotFoundException {
        if (c == null || !customers.containsKey(c.getId())) {
            throw new NotFoundException("No customer with ID " + (c == null ? "" : c.getId()) + ".");
        }
        customers.put(c.getId(), c);        // put on an existing key replaces the old value
        save();
        Logger.getInstance().log(LogType.CUSTOMER, "Customer updated: " + c.getId() + " "
                + c.getFullName() + " (" + c.getType() + ")");
    }

    /**
     * Called by InventoryService after each sale. PLACEHOLDER rule until the lecturer
     * answers: a NEW customer becomes RETURNING after the first purchase. RETURNING and
     * VIP stay as they are (VIP is given by hand with CUST_UPDATE).
     *
     * @param customerId the buyer's ID
     * @param total      the sale's total (not used by the current rule; kept for a
     *                   future one, like "VIP after spending a set amount")
     * @throws NotFoundException if no customer has this ID
     */
    public synchronized void recordPurchase(String customerId, double total)
            throws NotFoundException {
        Customer c = findById(customerId);  // same lock: a thread may re-enter its own lock
        if (c.getType().equals("NEW")) {
            Customer upgraded = new ReturningCustomer(c.getId(), c.getFullName(), c.getPhone());
            customers.put(upgraded.getId(), upgraded);
            save();
            Logger.getInstance().log(LogType.CUSTOMER, "Customer " + c.getId()
                    + " moved from NEW to RETURNING after a purchase");
            pushLater(upgraded);
        }
    }

    /**
     * Sends PUSH|CUSTOMER from a new thread (anonymous Runnable, lecture 09).
     * recordPurchase runs while we hold our lock, and InventoryService may hold its own
     * lock too; the rule is never to send network messages while holding a lock. The new
     * thread holds no lock, so it sends safely while this method returns at once.
     *
     * @param c the customer as it is now
     */
    private void pushLater(final Customer c) {
        new Thread(new Runnable() {
            public void run() {
                CustomerModule.pushCustomer(c);
            }
        }).start();
    }

    /**
     * Reads the customers file (lecture 04). Called once when the server starts.
     * A missing file means no customers yet. A bad line is skipped with a message on the
     * server console, so one bad line does not stop the server.
     */
    public synchronized void load() {
        customers.clear();
        File f = new File(fileName);
        if (!f.exists()) {
            System.out.println("No " + fileName + " yet: starting with no customers.");
            return;
        }
        Scanner s = null;
        try {
            s = new Scanner(f);
            while (s.hasNextLine()) {
                String line = s.nextLine();
                if (line.trim().length() == 0) {
                    continue;
                }
                String[] fields = line.split(",");
                if (fields.length != 4) {
                    System.out.println("Skipped bad customer line (needs 4 values): " + line);
                    continue;
                }
                try {
                    // The type is the 4th value; the factory picks the matching class.
                    Customer c = CustomerFactory.create(fields[3], fields[0], fields[1], fields[2]);
                    if (customers.containsKey(c.getId())) {
                        System.out.println("Skipped duplicate customer ID: " + line);
                    } else {
                        customers.put(c.getId(), c);
                    }
                } catch (InvalidInputException e) {
                    System.out.println("Skipped bad customer line (" + e.getMessage() + "): " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Could not read " + fileName + ": " + e.getMessage());
        } finally {
            if (s != null) {
                s.close();
            }
        }
        System.out.println("Loaded " + customers.size() + " customers.");
    }

    /**
     * Writes all customers to the file, replacing it (lecture 04). Called after every
     * change and on shutdown. A write error is printed on the server console.
     */
    public synchronized void save() {
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new File(fileName));
            for (Customer c : customers.values()) {
                c.save(pw);
            }
        } catch (FileNotFoundException e) {
            System.out.println("Could not save " + fileName + ": " + e.getMessage());
        } finally {
            if (pw != null) {
                pw.close();
            }
        }
    }
}
