package store.part_5_customers;

import java.util.Vector;

import store.common.Customer;
import store.common.InvalidInputException;
import store.common.NewCustomer;
import store.common.NotFoundException;
import store.common.ReturningCustomer;
import store.common.VipCustomer;
import store.part_1_server.Persistable;

/**
 * Keeps all the chain's customers (requirement 6). Singleton (lecture 08):
 * use {@code CustomerService.getInstance()}.
 * <p>
 * STUB: three fixed sample customers, one of each type; changes are not kept.
 * The real version keeps a HashMap by ID and data/customers.txt.
 * Signatures are final (Team API); callers' code will not change.
 * <p>
 * Owner: TeamMember#5.
 */
public class CustomerService implements Persistable {
    private static CustomerService instance = new CustomerService();

    /** Private: only getInstance gives out the one CustomerService (Singleton). */
    private CustomerService() {
    }

    /** @return the one CustomerService of the server */
    public static CustomerService getInstance() {
        return instance;
    }

    /** STUB sample data: one customer of each type. */
    private Vector<Customer> sample() {
        Vector<Customer> v = new Vector<Customer>();
        v.add(new NewCustomer("111111111", "Dana Levi", "0501111111"));
        v.add(new ReturningCustomer("222222222", "Avi Cohen", "0502222222"));
        v.add(new VipCustomer("333333333", "Noa Mizrahi", "0503333333"));
        return v;
    }

    /**
     * Finds a customer by ID.
     *
     * @param id the customer's ID
     * @return the customer
     * @throws NotFoundException if no customer has this ID
     */
    public synchronized Customer findById(String id) throws NotFoundException {
        for (Customer c : sample()) {
            if (c.getId().equals(id)) {
                return c;
            }
        }
        throw new NotFoundException("No customer with ID " + id + ".");
    }

    /** @return a new Vector with all customers, safe to loop over */
    public synchronized Vector<Customer> getAll() {
        return sample();
    }

    /**
     * Adds a new customer.
     *
     * @param c the customer
     * @throws InvalidInputException if a customer with this ID already exists
     */
    public synchronized void add(Customer c) throws InvalidInputException {
        // STUB: nothing is kept.
    }

    /**
     * Replaces a customer's details, possibly with a new type.
     *
     * @param c the customer with the new details (same ID)
     * @throws NotFoundException if no customer has this ID
     */
    public synchronized void update(Customer c) throws NotFoundException {
        // STUB: nothing is kept.
    }

    /**
     * Called by InventoryService after each sale; may upgrade the customer's type.
     *
     * @param customerId the buyer's ID
     * @param total      the sale's total
     * @throws NotFoundException if no customer has this ID
     */
    public synchronized void recordPurchase(String customerId, double total)
            throws NotFoundException {
        // STUB: nothing is kept.
    }

    /** Reads data/customers.txt. STUB: does nothing. */
    public void load() {
    }

    /** Writes data/customers.txt. STUB: does nothing. */
    public void save() {
    }
}
