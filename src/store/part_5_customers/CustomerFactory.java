package store.part_5_customers;

import store.common.Customer;
import store.common.InvalidInputException;
import store.common.NewCustomer;
import store.common.ReturningCustomer;
import store.common.VipCustomer;

/**
 * Builds the right Customer subclass from a type word (Factory pattern, lecture 08).
 * This is the only place that turns "NEW" / "RETURNING" / "VIP" into a class, so
 * adding a new customer type later means changing only this method.
 * <p>
 * Owner: TeamMember#5. Signature fixed by the Team API.
 */
public class CustomerFactory {

    /**
     * Creates a customer of the given type.
     *
     * @param type     NEW, RETURNING or VIP (case and spaces around it are ignored)
     * @param id       Israeli ID, 9 digits
     * @param fullName first and last name
     * @param phone    phone number
     * @return a NewCustomer, ReturningCustomer or VipCustomer
     * @throws InvalidInputException if the type word is not one of the three
     */
    public static Customer create(String type, String id, String fullName, String phone)
            throws InvalidInputException {
        String t = (type == null) ? "" : type.trim().toUpperCase();
        if (t.equals("NEW")) {
            return new NewCustomer(id, fullName, phone);
        }
        if (t.equals("RETURNING")) {
            return new ReturningCustomer(id, fullName, phone);
        }
        if (t.equals("VIP")) {
            return new VipCustomer(id, fullName, phone);
        }
        throw new InvalidInputException("Customer type must be NEW, RETURNING or VIP.");
    }
}
