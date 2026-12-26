package store.common;

import java.io.PrintWriter;
import java.util.Scanner;

/**
 * One employee of the chain (requirement 8): full name, ID, phone, bank account,
 * branch, employee number and role.
 * <p>
 * Owner: TeamMember#3. Fields and their order are fixed by the Team API.
 * An Employee never changes after it is created (no setters). To edit an employee,
 * EmployeeService replaces the object with a new one. This makes it safe to hand the
 * same object to many threads (lecture 09) without locking.
 * <p>
 * File format (lecture 04), one line in data/employees.txt:
 * <pre>id,fullName,phone,bankAccount,branchId,employeeNumber,role</pre>
 */
public class Employee {
    private final String id;
    private final String fullName;
    private final String phone;
    private final String bankAccount;
    private final int branchId;
    private final int employeeNumber;
    private final Role role;

    /**
     * Creates an employee with all its fields, in Team API order.
     * The values are not checked here; EmployeeService checks them before saving.
     *
     * @param id             Israeli ID, 9 digits
     * @param fullName       first and last name
     * @param phone          phone number, 10 digits
     * @param bankAccount    bank account number
     * @param branchId       the branch the employee works in
     * @param employeeNumber unique employee number in the chain
     * @param role           the employee's job
     */
    public Employee(String id, String fullName, String phone, String bankAccount,
                    int branchId, int employeeNumber, Role role) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.bankAccount = bankAccount;
        this.branchId = branchId;
        this.employeeNumber = employeeNumber;
        this.role = role;
    }

    /**
     * Reads one employee from one line of a text file (lecture 04: a constructor
     * that takes a Scanner reads the fields in the same order save wrote them).
     *
     * @param s a Scanner on the file, positioned at the start of a line
     * @throws InvalidInputException if the line does not have 7 valid fields
     */
    public Employee(Scanner s) throws InvalidInputException {
        String line = s.nextLine();
        String[] f = line.split(",");
        if (f.length != 7) {
            throw new InvalidInputException("Bad employee line (needs 7 values): " + line);
        }
        try {
            this.id = f[0].trim();
            this.fullName = f[1].trim();
            this.phone = f[2].trim();
            this.bankAccount = f[3].trim();
            this.branchId = Integer.parseInt(f[4].trim());
            this.employeeNumber = Integer.parseInt(f[5].trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Bad number in employee line: " + line);
        }
        this.role = Role.parse(f[6]);
    }

    /**
     * Writes this employee as one line (lecture 04).
     *
     * @param pw an open PrintWriter; the caller closes it
     */
    public void save(PrintWriter pw) {
        pw.println(id + "," + fullName + "," + phone + "," + bankAccount + ","
                + branchId + "," + employeeNumber + "," + role.name());
    }

    /** @return the Israeli ID (9 digits) */
    public String getId() { return id; }

    /** @return the full name */
    public String getFullName() { return fullName; }

    /** @return the phone number (10 digits) */
    public String getPhone() { return phone; }

    /** @return the bank account number */
    public String getBankAccount() { return bankAccount; }

    /** @return the branch id */
    public int getBranchId() { return branchId; }

    /** @return the unique employee number */
    public int getEmployeeNumber() { return employeeNumber; }

    /** @return the role */
    public Role getRole() { return role; }

    /**
     * Two employees are equal when they have the same ID, so Vector.contains and
     * HashMap work (lecture 05). EmployeeService also keeps employee numbers unique.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee)) return false;
        return id.equals(((Employee) o).id);
    }

    /** @return a hash code based on the ID, matching equals */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /** @return a readable one-line description (without the bank account, for privacy) */
    @Override
    public String toString() {
        return "#" + employeeNumber + " " + fullName + " (" + role.getDisplayName()
                + ", branch " + branchId + ", ID " + id + ", phone " + phone + ")";
    }
}
