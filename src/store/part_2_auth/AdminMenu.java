package store.part_2_auth;

import store.common.Protocol;
import store.common.Role;
import store.common.StoreException;
import store.part_1_client.ClientConnection;
import store.part_1_client.MenuSection;

import java.util.Scanner;

/** The admin option of the client's main menu: add, edit and block users, and change the password policy. */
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
            System.out.println("3. Edit a user");
            System.out.println("4. Block a user");
            System.out.println("5. Remove a block");
            System.out.println("0. Back");
            System.out.print("Choose option: ");
            String choice = in.nextLine().trim();

            if (choice.equals("0")) {
                return;
            } else if (choice.equals("1")) {
                addUser(in);
            } else if (choice.equals("2")) {
                changePolicy(in);
            } else if (choice.equals("3")) {
                editUser(in);
            } else if (choice.equals("4")) {
                setBlocked(in, true);
            } else if (choice.equals("5")) {
                setBlocked(in, false);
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

    /** Asks for the new details of a user, and sends USER_UPDATE to the server. */
    private void editUser(Scanner in) {
        String username = readText(in, "Username to edit: ");
        System.out.println("Press Enter to keep a value as it is.");
        String password = readText(in, "New password: ");
        String employeeNumber = readText(in, "Employee number: ");
        String admin = "";
        if (readYesNo(in, "Change the admin permission? (y/n): ")) {
            admin = "" + readYesNo(in, "Is this user an admin? (y/n): ");
        }

        String line = Protocol.build(AuthCommands.USER_UPDATE, username, password, employeeNumber, admin);
        send(line, "The user " + username + " was updated.");
    }

    /** Asks for a username, and sends USER_BLOCK to the server. */
    private void setBlocked(Scanner in, boolean block) {
        String username = readText(in, "Username: ");
        String line = Protocol.build(AuthCommands.USER_BLOCK, username, "" + block);
        if (block) {
            send(line, "The user " + username + " is blocked from the next login.");
        } else {
            send(line, "The user " + username + " can log in again.");
        }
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
