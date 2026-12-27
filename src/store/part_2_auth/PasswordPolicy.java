package store.part_2_auth;

import store.common.InvalidInputException;

import java.io.PrintWriter;
import java.util.Scanner;

/**
 * The password rules that the admin sets: minimum length, a digit and a letter.
 * A policy never changes after it is created.
 */
public class PasswordPolicy {
    private final int minLength;
    private final boolean needDigit;
    private final boolean needLetter;

    /**
     * Creates a policy with all its rules.
     *
     * @param minLength  the minimum number of characters
     * @param needDigit  true if a password must have at least one digit
     * @param needLetter true if a password must have at least one letter
     */
    public PasswordPolicy(int minLength, boolean needDigit, boolean needLetter) {
        this.minLength = minLength;
        this.needDigit = needDigit;
        this.needLetter = needLetter;
    }

    /**
     * Reads the policy from one line, in the same order that save writes it.
     *
     * @param sc a Scanner on the file, at the start of a line
     * @throws InvalidInputException if the line does not have 3 valid values
     */
    public PasswordPolicy(Scanner sc) throws InvalidInputException {
        String[] f = sc.nextLine().split(",");
        if(f.length != 3){
            throw new InvalidInputException("Bad policy line: it needs 3 values.");
        }
        try{
            this.minLength = Integer.parseInt(f[0].trim());
        } catch(NumberFormatException e){
            throw new InvalidInputException("Bad minimum length in the policy file.");
        }
        this.needDigit = Boolean.parseBoolean(f[1].trim());
        this.needLetter = Boolean.parseBoolean(f[2].trim());
    }

    /**
     * Checks a password against the rules. Does nothing if the password is good.
     *
     * @param password the password to check
     * @throws InvalidInputException if the password breaks a rule
     */
    public void check(String password) throws InvalidInputException {
        if(password.length() < minLength) {
            throw new InvalidInputException("The password must have at least " + minLength + " characters.");
        }

        boolean hasDigit = false;
        boolean hasLetter = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isDigit(ch)) {
                hasDigit = true;
            }
            else if (Character.isLetter(ch)) {
                hasLetter = true;
            }
        }

        if(needDigit && !hasDigit) {
            throw new InvalidInputException("The password must have at least one digit.");
        }
        if(needLetter && !hasLetter) {
            throw new InvalidInputException("The password must have at least one letter.");
        }
    }

    /**
     * Writes the policy as one line: minLength,needDigit,needLetter
     *
     * @param pw an open PrintWriter; the caller closes it
     */
    public void save(PrintWriter pw) {
        pw.println(minLength + "," + needDigit + "," + needLetter);
    }
}
