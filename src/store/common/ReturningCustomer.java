package store.common;

import java.util.Scanner;

/**
 * A customer who has bought before (requirement 6).
 * <p>
 * Owner: TeamMember#5.
 */
public class ReturningCustomer extends Customer {
    /** PLACEHOLDER deal until the lecturer answers: 10% off. Change only this number. */
    private static final double DISCOUNT = 0.10;

    /**
     * Creates a customer of this type, fields in Team API order.
     *
     * @param id       Israeli ID, 9 digits
     * @param fullName first and last name
     * @param phone    phone number
     */
    public ReturningCustomer(String id, String fullName, String phone) {
        super(id, fullName, phone);
    }

    /**
     * Reads a customer of this type from one line of a text file (lecture 04).
     *
     * @param s a Scanner on the file, positioned at the start of a line
     * @throws InvalidInputException if the line does not have 4 values
     */
    public ReturningCustomer(Scanner s) throws InvalidInputException {
        super(s);
    }

    /**
     * This type's deal: 10% off the full price.
     *
     * @param base the full price before any deal
     * @return the price after the deal
     */
    @Override
    public double calculatePrice(double base) {
        return base * (1 - DISCOUNT);
    }

    /** @return "RETURNING" */
    @Override
    public String getType() {
        return "RETURNING";
    }
}
