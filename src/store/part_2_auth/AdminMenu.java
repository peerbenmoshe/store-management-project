package store.part_2_auth;

import store.common.Protocol;
import store.common.Role;
import store.common.StoreException;
import store.part_1_client.ClientConnection;
import store.part_1_client.MenuSection;

import java.util.Scanner;

/** The admin option of the client's main menu: add a user and change the password policy. */
public class AdminMenu implements MenuSection {

    /** @return the title in the main menu */
    @Override
    public String getTitle() {
        return "Users and password policy";
    }

    /** Allowed only for an admin. The server checks it again. */
    @Override
    public boolean isAllowed(Role role, boolean admin) {
        return admin;
    }

    /** Shows the sub-menu until the admin chooses 0. */
    @Override
    public void run(Scanner in) {
        while (true) {
            System.out.println("\n=== Users and password policy ===");
            System.out.println("1. Add a user");
            System.out.println("2. Change the password policy");
            System.out.println("0. Back");
            System.out.print("Choose option: ");
            String choice = in.nextLine().trim();

            if (choice.equals("0")) {
                return;
            } else if (choice.equals("1")) {
                addUser(in);
            } else if (choice.equals("2")) {
                changePolicy(in);
            } else {
                System.out.println("No such option.");
            }
        }
    }

    /** Asks for the details of a new user, and sends USER_ADD to the server. */
    private void addUser(Scanner in) {
        String username = readText(in, "Username: ");
        String password = readText(in, "Password: ");
        String employeeNumber = readText(in, "Employee number: ");
        boolean admin = readYesNo(in, "Is this user an admin? (y/n): ");

        String line = Protocol.build(Protocol.CMD_USER_ADD, username, password, employeeNumber, "" + admin);
        send(line, "The user " + username + " was created.");
    }

    /** Asks for the new password rules, and sends POLICY_SET to the server. */
    private void changePolicy(Scanner in) {
        String minLength = readText(in, "Minimum length: ");
        boolean needDigit = readYesNo(in, "Must a password have a digit? (y/n): ");
        boolean needLetter = readYesNo(in, "Must a password have a letter? (y/n): ");

        String line = Protocol.build(Protocol.CMD_POLICY_SET, minLength, "" + needDigit, "" + needLetter);
        send(line, "The password policy was saved.");
    }

    /** Sends one line to the server, and prints the success message or the server's error. */
    private void send(String line, String successMessage) {
        try {
            ClientConnection.getInstance().request(line);
            System.out.println(successMessage);
        } catch (StoreException e) {
            System.out.println(e.getMessage());
        }
    }

    /** Asks one question and returns the answer, without the characters that separate fields. */
    private String readText(Scanner in, String question) {
        System.out.print(question);
        return AuthMenu.clean(in.nextLine());
    }

    /** Asks a yes or no question until the answer is y or n. */
    private boolean readYesNo(Scanner in, String question) {
        while (true) {
            System.out.print(question);
            String answer = in.nextLine().trim();
            if (answer.equalsIgnoreCase("y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Please type y or n.");
        }
    }
}
