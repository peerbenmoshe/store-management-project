package store.part_3_employees;

import java.util.Scanner;
import store.common.Employee;
import store.common.Role;
import store.common.StoreException;
import store.part_1_client.ClientConnection;
import store.part_1_client.ClientMain;
import store.part_1_client.MenuSection;

/**
 * The "Employees" section of the client's main menu (requirement 8).
 * It only reads input and sends EMP_* lines through ClientConnection; the server
 * does the real checks and work.
 * <p>
 * Every user sees "list employees". Only an admin or a shift manager sees add and
 * update, and only an admin sees remove. The server checks this again.
 * <p>
 * Part 1 adds it to the main menu with: {@code ClientMain.registerMenu(new EmployeeMenu());}
 */
public class EmployeeMenu implements MenuSection {
    /**
     * Whether the user is an admin. The MenuSection API gives it only to isAllowed,
     * so we remember it there (ClientMain calls isAllowed before run).
     */
    private boolean admin;

    /** @return the title in the main menu */
    public String getTitle() {
        return "Employees";
    }

    /** Every logged-in user may list employees, so the section is always shown. */
    public boolean isAllowed(Role role, boolean admin) {
        this.admin = admin;
        return admin || role != null;
    }

    /** The sub-menu loop (lecture 02: menu with an exit option). */
    public void run(Scanner in) {
        Employee me = ClientMain.getCurrentUser();
        Role myRole = (me == null) ? null : me.getRole();
        boolean canEdit = admin || myRole == Role.SHIFT_MANAGER;

        while (true) {
            System.out.println();
            System.out.println("--- Employees ---");
            System.out.println("1. List employees");
            if (canEdit) System.out.println("2. Add employee");
            if (canEdit) System.out.println("3. Update employee");
            if (admin) System.out.println("4. Remove employee");
            System.out.println("0. Back");
            int choice = readInt(in, "Choice: ");
            try {
                if (choice == 0) {
                    return;
                } else if (choice == 1) {
                    listEmployees(in, me);
                } else if (choice == 2 && canEdit) {
                    sendEmployee(in, me, "EMP_ADD");
                } else if (choice == 3 && canEdit) {
                    sendEmployee(in, me, "EMP_UPDATE");
                } else if (choice == 4 && admin) {
                    removeEmployee(in);
                } else {
                    System.out.println("No such option.");
                }
            } catch (StoreException e) {
                // The server's message is a full sentence; show it as is.
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    /** EMP_LIST: a table of the employees of a branch. */
    private void listEmployees(Scanner in, Employee me) throws StoreException {
        int branchId = (admin || me == null) ? readInt(in, "Branch id: ") : me.getBranchId();
        String reply = ClientConnection.getInstance().request("EMP_LIST|" + branchId);
        if (reply.length() == 0) {
            System.out.println("No employees in branch " + branchId + ".");
            return;
        }
        System.out.printf("%-8s %-25s %s%n", "Number", "Name", "Role");
        String[] records = reply.split(";");
        for (String rec : records) {
            String[] v = rec.split(",");
            if (v.length == 3) System.out.printf("%-8s %-25s %s%n", v[0], v[1], v[2]);
        }
    }

    /** EMP_ADD or EMP_UPDATE: asks for all the fields and sends them. */
    private void sendEmployee(Scanner in, Employee me, String command) throws StoreException {
        if (command.equals("EMP_UPDATE")) {
            System.out.println("Type the employee number, then ALL the details again (new values).");
        }
        int number = readInt(in, "Employee number: ");
        String id = readDigits(in, "ID (9 digits): ", 9, 9);
        String name = readText(in, "Full name: ");
        String phone = readDigits(in, "Phone (10 digits): ", 10, 10);
        String bank = readDigits(in, "Bank account (4-15 digits): ", 4, 15);
        int branchId = (admin || me == null) ? readInt(in, "Branch id: ") : me.getBranchId();
        Role role = readRole(in, admin);
        String line = command + "|" + id + "|" + name + "|" + phone + "|" + bank + "|"
                + branchId + "|" + number + "|" + role.name();
        System.out.println("Server: " + ClientConnection.getInstance().request(line));
    }

    /** EMP_REMOVE, after a yes/no question. */
    private void removeEmployee(Scanner in) throws StoreException {
        int number = readInt(in, "Employee number to remove: ");
        String answer = readText(in, "Remove employee " + number + "? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            System.out.println("Server: " + ClientConnection.getInstance().request("EMP_REMOVE|" + number));
        } else {
            System.out.println("Cancelled.");
        }
    }

    /** Asks for a role by number. A shift manager may not choose SHIFT_MANAGER. */
    private static Role readRole(Scanner in, boolean admin) {
        while (true) {
            System.out.println("Role: " + (admin ? "1. Shift manager  " : "") + "2. Cashier  3. Seller");
            int r = readInt(in, "Role: ");
            if (r == 1 && admin) return Role.SHIFT_MANAGER;
            if (r == 2) return Role.CASHIER;
            if (r == 3) return Role.SELLER;
            System.out.println("Please choose one of the numbers shown.");
        }
    }

    // ------------------------------------------------- input helpers (lectures 01-03)
    // Package-private so ReportMenu can use them too.

    /**
     * Reads one line and replaces the protocol's separators '|', ';' and ','
     * with spaces (Team API format rules).
     */
    static String readText(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().replace('|', ' ').replace(';', ' ').replace(',', ' ').trim();
            if (s.length() > 0) return s;
            System.out.println("Please type something.");
        }
    }

    /** Reads a whole number, asking again until the input is valid (lecture 03). */
    static int readInt(Scanner in, String prompt) {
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

    /** Reads a string of digits whose length is between min and max. */
    static String readDigits(Scanner in, String prompt, int min, int max) {
        while (true) {
            String s = readText(in, prompt);
            boolean ok = s.length() >= min && s.length() <= max;
            for (int i = 0; ok && i < s.length(); i++) {
                if (!Character.isDigit(s.charAt(i))) ok = false;
            }
            if (ok) return s;
            System.out.println(min == max ? "Please type exactly " + min + " digits."
                    : "Please type " + min + " to " + max + " digits.");
        }
    }
}
