package store.part_5_customers;

import java.util.Vector;

import store.common.Customer;
import store.common.InvalidInputException;
import store.common.StoreException;
import store.part_1_server.ClientHandler;
import store.part_1_server.CommandHandler;
import store.part_1_server.RequestRouter;
import store.part_1_server.Server;
import store.part_2_auth.Permissions;

/**
 * Connects CustomerService to the server: one CommandHandler per CUST_* command,
 * registered with Part 1's RequestRouter (Command pattern, lecture 08). Each handler is an
 * anonymous class (lecture 09).
 * <p>
 * Customers are chain-wide (requirement 6), so any logged-in employee may list, add and
 * update them, and every change is pushed to every client with PUSH|CUSTOMER.
 * The push is sent after CustomerService has returned, so no lock is held while sending.
 * <p>
 * Owner: TeamMember#5. registerAll and the command formats are fixed by the Team API.
 */
public class CustomerModule {
    // Command words. When Part 1 publishes the Protocol class, move these there.
    /** CUST_ADD|id|fullName|phone|type  reply: created */
    public static final String CUST_ADD = "CUST_ADD";
    /** CUST_UPDATE|id|fullName|phone|type  reply: updated */
    public static final String CUST_UPDATE = "CUST_UPDATE";
    /** CUST_LIST  reply: id,fullName,phone,type;... */
    public static final String CUST_LIST = "CUST_LIST";
    /** Push type: PUSH|CUSTOMER|id,fullName,phone,type */
    public static final String PUSH_CUSTOMER = "CUSTOMER";

    private CustomerModule() {
    }

    /** Registers the three CUST_* commands. Part 1's server calls it once on start. */
    public static void registerAll() {
        RequestRouter router = RequestRouter.getInstance();

        router.register(CUST_ADD, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireLogin(client);
                Customer c = parseCustomer(fields);
                CustomerService.getInstance().add(c);
                pushCustomer(c);
                return "created";
            }
        });

        router.register(CUST_UPDATE, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireLogin(client);
                Customer c = parseCustomer(fields);
                CustomerService.getInstance().update(c);
                pushCustomer(c);
                return "updated";
            }
        });

        router.register(CUST_LIST, new CommandHandler() {
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireLogin(client);
                // getAll returns a copy, so this loop needs no lock.
                Vector<Customer> all = CustomerService.getInstance().getAll();
                StringBuilder sb = new StringBuilder();
                for (Customer c : all) {
                    if (sb.length() > 0) {
                        sb.append(';');
                    }
                    sb.append(c.toLine());
                }
                return sb.toString();
            }
        });
    }

    /**
     * Tells every client that a customer was added or changed. Must be called while
     * holding no lock (Team API thread-safety rule).
     *
     * @param c the customer as it is now
     */
    static void pushCustomer(Customer c) {
        Server.sendToAll("PUSH|" + PUSH_CUSTOMER + "|" + c.toLine());
    }

    /**
     * Builds a customer from fields 1..4 of a CUST_ADD / CUST_UPDATE line.
     * CustomerFactory checks the type and the details.
     *
     * @param f the command's fields; f[0] is the command word
     * @return the new customer object
     * @throws InvalidInputException if the line has the wrong number of fields or bad details
     */
    private static Customer parseCustomer(String[] f) throws InvalidInputException {
        if (f.length != 5) {
            throw new InvalidInputException("Wrong command format. Use: " + f[0] + "|id|fullName|phone|type");
        }
        return CustomerFactory.create(f[4], f[1], f[2], f[3]);
    }
}
