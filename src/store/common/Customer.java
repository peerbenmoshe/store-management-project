package store.common;

import java.io.PrintWriter;
import java.util.Scanner;

/**
 * A customer of the chain (requirement 6): ID, full name and phone.
 * Customers are chain-wide, not per branch.
 * <p>
 * This class is abstract (lecture 06): there is no "plain" customer, only a
 * NewCustomer, ReturningCustomer or VipCustomer. Each subclass gives its own deal by
 * overriding calculatePrice, so a caller just writes {@code customer.calculatePrice(base)}
 * and the right deal runs without checking the type (polymorphism, lecture 07).
 * <p>
 * A Customer never changes after it is created (no setters). To change a customer,
 * even its type, CustomerService replaces the object with a new one built by
 * CustomerFactory. That makes it safe to share between client threads (lecture 09).
 * <p>
 * Owner: TeamMember#5. Fields and their order are fixed by the Team API.
 * File format (lecture 04), one line in data/customers.txt:
 * <pre>id,fullName,phone,type</pre>
 */
public abstract class Customer {
    private final String id;
    private final String fullName;
    private final String phone;

    /**
     * Creates a customer with all its fields, in Team API order.
     * The values are not checked here; CustomerService checks them before saving.
     *
     * @param id       Israeli ID, 9 digits
     * @param fullName first and last name
     * @param phone    phone number
     */
    protected Customer(String id, String fullName, String phone) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
    }

    /**
     * Reads one customer from one line of a text file (lecture 04). The line has
     * 4 values; the 4th (the type) is not stored, because the subclass itself is the type.
     *
     * @param s a Scanner on the file, positioned at the start of a line
     * @throws InvalidInputException if the line does not have 4 values
     */
    protected Customer(Scanner s) throws InvalidInputException {
        String line = s.nextLine();
        String[] f = line.split(",");
        if (f.length != 4) {
            throw new InvalidInputException("Bad customer line (needs 4 values): " + line);
        }
        this.id = f[0].trim();
        this.fullName = f[1].trim();
        this.phone = f[2].trim();
    }

    /**
     * Returns the price this customer pays, after this customer type's deal.
     *
     * @param base the full price before any deal
     * @return the price after the deal
     */
    public abstract double calculatePrice(double base);

    /**
     * Returns this customer's type word.
     *
     * @return "NEW", "RETURNING" or "VIP"
     */
    public abstract String getType();

    /** @return the customer's ID */
    public String getId() {
        return id;
    }

    /** @return the customer's full name */
    public String getFullName() {
        return fullName;
    }

    /** @return the customer's phone number */
    public String getPhone() {
        return phone;
    }

    /**
     * Returns this customer as one line: id,fullName,phone,type.
     * The same text is used in customers.txt, in CUST_LIST and in PUSH|CUSTOMER.
     *
     * @return the line, without a line break
     */
    public String toLine() {
        return id + "," + fullName + "," + phone + "," + getType();
    }

    /**
     * Writes this customer as one line (lecture 04).
     *
     * @param pw an open PrintWriter; the caller closes it
     */
    public void save(PrintWriter pw) {
        pw.println(toLine());
    }

    /**
     * Two customers are equal when they have the same ID (lecture 05),
     * whatever their type, name or phone.
     *
     * @param o the other object
     * @return true if o is a Customer with the same ID
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Customer)) {
            return false;
        }
        return id.equals(((Customer) o).id);
    }

    /**
     * Matches equals: built from the ID only.
     *
     * @return the hash code of the ID
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /** @return a readable line, for printing on the console */
    @Override
    public String toString() {
        return fullName + " (ID " + id + ", " + phone + ", " + getType() + ")";
    }
}
