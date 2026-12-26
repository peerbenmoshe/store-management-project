package store.part_5_customers;

import java.util.Scanner;

import store.common.Role;
import store.common.StoreException;
import store.part_1_client.ClientConnection;
import store.part_1_client.MenuSection;
import store.part_1_client.PushListener;

/**
 * The "Customers" section of the client's main menu (requirement 6).
 * It only reads input and sends CUST_* lines through ClientConnection; the server does
 * the real checks and work. Every logged-in employee may use it: customers are chain-wide.
 * <p>
 * It also listens for PUSH|CUSTOMER (Observer pattern, lecture 08), so when any branch adds
 * or changes a customer, this client prints a notice at once.
 * <p>
 * Part 1 adds it to the main menu with: {@code ClientMain.registerMenu(new CustomerMenu());}
 * <p>
 * Owner: TeamMember#5.
 */
public class CustomerMenu implements MenuSection {

    /** Creates the section and starts listening for customer changes. */
    public CustomerMenu() {
        ClientConnection.getInstance().addPushListener(CustomerModule.PUSH_CUSTOMER, new PushListener() {
            // Runs on Part 1's listener thread, not on the menu thread.
            public void onPush(String[] fields) {
                if (fields.length < 3) {
                    return;
                }
                String[] v = fields[2].split(",");
                if (v.length == 4) {
                    System.out.println();
                    System.out.println("[Customer update] " + v[1] + " (ID " + v[0] + ", "
                            + v[2] + ") is now " + v[3]);
                }
            }
        });
    }

    /** @return the title in the main menu */
    public String getTitle() {
        return "Customers";
    }

    /** Every logged-in user may work with customers. */
    public boolean isAllowed(Role role, boolean admin) {
        return admin || role != null;
    }

    /** The sub-menu loop (lecture 02: menu with an exit option). */
    public void run(Scanner in) {
        while (true) {
            System.out.println();
            System.out.println("--- Customers ---");
            System.out.println("1. List customers");
            System.out.println("2. Add customer");
            System.out.println("3. Update customer");
            System.out.println("0. Back");
            int choice = readInt(in, "Choice: ");
            try {
                if (choice == 0) {
                    return;
                } else if (choice == 1) {
                    listCustomers();
                } else if (choice == 2) {
                    sendCustomer(in, CustomerModule.CUST_ADD);
                } else if (choice == 3) {
                    sendCustomer(in, CustomerModule.CUST_UPDATE);
                } else {
                    System.out.println("No such option.");
                }
            } catch (StoreException e) {
                // The server's message is a full sentence; show it as is.
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    /** CUST_LIST: a table of all the chain's customers. */
    private void listCustomers() throws StoreException {
        String reply = ClientConnection.getInstance().request(CustomerModule.CUST_LIST);
        if (reply.length() == 0) {
            System.out.println("There are no customers yet.");
            return;
        }
        System.out.printf("%-10s %-25s %-11s %s%n", "ID", "Name", "Phone", "Type");
        String[] records = reply.split(";");
        for (String rec : records) {
            String[] v = rec.split(",");
            if (v.length == 4) {
                System.out.printf("%-10s %-25s %-11s %s%n", v[0], v[1], v[2], v[3]);
            }
        }
    }

    /** CUST_ADD or CUST_UPDATE: asks for all the details and sends them. */
    private void sendCustomer(Scanner in, String command) throws StoreException {
        if (command.equals(CustomerModule.CUST_UPDATE)) {
            System.out.println("Type the customer's ID, then ALL the details again (new values).");
        }
        String id = readDigits(in, "ID (9 digits): ", 9);
        String name = readText(in, "Full name: ");
        String phone = readDigits(in, "Phone (10 digits): ", 10);
        String type = readType(in);
        String line = command + "|" + id + "|" + name + "|" + phone + "|" + type;
        System.out.println("Server: " + ClientConnection.getInstance().request(line));
    }

    /** Asks for the customer type by number. */
    private static String readType(Scanner in) {
        while (true) {
            System.out.println("Type: 1. New  2. Returning  3. VIP");
            int t = readInt(in, "Type: ");
            if (t == 1) {
                return "NEW";
            }
            if (t == 2) {
                return "RETURNING";
            }
            if (t == 3) {
                return "VIP";
            }
            System.out.println("Please choose 1, 2 or 3.");
        }
    }

    // ------------------------------------------------- input helpers (lectures 01-03)

    /**
     * Reads one non-empty line and replaces the protocol's separators '|', ';' and ','
     * with spaces (Team API format rules).
     */
    private static String readText(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().replace('|', ' ').replace(';', ' ').replace(',', ' ').trim();
            if (s.length() > 0) {
                return s;
            }
            System.out.println("Please type something.");
        }
    }

    /** Reads a whole number, asking again until the input is valid (lecture 03). */
    private static int readInt(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Please type a whole number.");
            }
        }
    }

    /** Reads exactly length digits, asking again until the input is valid. */
    private static String readDigits(Scanner in, String prompt, int length) {
        while (true) {
            String s = readText(in, prompt);
            boolean ok = s.length() == length;
            for (int i = 0; ok && i < s.length(); i++) {
                if (!Character.isDigit(s.charAt(i))) {
                    ok = false;
                }
            }
            if (ok) {
                return s;
            }
            System.out.println("Please type exactly " + length + " digits.");
        }
    }
}
