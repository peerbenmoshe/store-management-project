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
 * It also checks the details, so every customer made here (typed by a user or read
 * from customers.txt) is valid. The checks match Part 3's checks for employees.
 * <p>
 * Owner: TeamMember#5. create's signature is fixed by the Team API.
 */
public class CustomerFactory {

    /**
     * Creates a customer of the given type, after checking its details.
     *
     * @param type     NEW, RETURNING or VIP (case and spaces around it are ignored)
     * @param id       Israeli ID, 9 digits
     * @param fullName first and last name
     * @param phone    phone number, 10 digits
     * @return a NewCustomer, ReturningCustomer or VipCustomer
     * @throws InvalidInputException if the type word is unknown or a detail is not valid
     */
    public static Customer create(String type, String id, String fullName, String phone)
            throws InvalidInputException {
        id = (id == null) ? "" : id.trim();
        fullName = (fullName == null) ? "" : fullName.trim();
        phone = (phone == null) ? "" : phone.trim();
        check(id, fullName, phone);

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

    /**
     * Checks a customer's details. Package-private: CustomerService uses it too.
     *
     * @param id       must be exactly 9 digits
     * @param fullName must have at least 2 letters and no , | or ; (they separate fields)
     * @param phone    must be exactly 10 digits
     * @throws InvalidInputException with a readable message for the first problem found
     */
    static void check(String id, String fullName, String phone) throws InvalidInputException {
        if (!isDigits(id, 9)) {
            throw new InvalidInputException("Customer ID must be exactly 9 digits.");
        }
        if (fullName == null || fullName.trim().length() < 2) {
            throw new InvalidInputException("Full name must have at least 2 letters.");
        }
        if (fullName.indexOf(',') >= 0 || fullName.indexOf('|') >= 0 || fullName.indexOf(';') >= 0) {
            throw new InvalidInputException("Full name may not contain , | or ;.");
        }
        if (!isDigits(phone, 10)) {
            throw new InvalidInputException("Phone must be exactly 10 digits.");
        }
    }

    /**
     * @param text   the text to check, may be null
     * @param length the exact number of digits wanted
     * @return true if text is exactly that many digits (lecture 01: charAt in a loop)
     */
    private static boolean isDigits(String text, int length) {
        if (text == null || text.length() != length) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
