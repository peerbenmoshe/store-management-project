package store.common;

import java.io.PrintWriter;
import java.util.Scanner;

/**
 * One user who can log in to the system.
 * The account is linked to an employee by the employee number.
 * An account never changes after it is created.
 */
public class UserAccount {
    private final String username;
    private final String password;
    private final int employeeNumber;
    private final boolean admin;

    /**
     * Creates an account with all its fields.
     *
     * @param username       the unique login name
     * @param password       the password
     * @param employeeNumber the number of the linked employee
     * @param admin          true if this user is an admin
     */
    public UserAccount(String username, String password, int employeeNumber, boolean admin) {
        this.username = username;
        this.password = password;
        this.employeeNumber = employeeNumber;
        this.admin = admin;
    }

    /**
     * Reads one account from one line, in the same order that save writes it.
     *
     * @param sc a Scanner on the file, at the start of a line
     * @throws InvalidInputException if the line does not have 4 valid values
     */
    public UserAccount(Scanner sc) throws InvalidInputException {
        String[] f = sc.nextLine().split(",");
        if(f.length != 4){
            throw new InvalidInputException("Bad user line: it needs 4 values.");
        }
        this.username = f[0].trim();
        this.password = f[1];
        try{
            this.employeeNumber = Integer.parseInt(f[2].trim());
        } catch (NumberFormatException e){
            throw new InvalidInputException("Bad employee number for user " + f[0] + ".");
        }
        this.admin = Boolean.parseBoolean(f[3].trim());
    }

    /** @return the login name */
    public String getUsername() {
        return username;
    }

    /** @return the password */
    public String getPassword() {
        return password;
    }

    /** @return the number of the linked employee */
    public int getEmployeeNumber() {
        return employeeNumber;
    }

    /** @return true if this user is an admin */
    public boolean isAdmin() {
        return admin;
    }

    /**
     * Writes this account as one line: username,password,employeeNumber,admin
     *
     * @param pw an open PrintWriter; the caller closes it
     */
    public void save(PrintWriter pw) {
        pw.println(username + "," + password + "," + employeeNumber + "," + admin);
    }

    /** Two accounts are equal when they have the same username. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserAccount)) return false;
        UserAccount other = (UserAccount) o;
        return username.equals(other.username);
    }

    /** @return a hash code based on the username, matching equals */
    @Override
    public int hashCode() {
        return username.hashCode();
    }
}
