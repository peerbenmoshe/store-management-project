package store.part_3_employees;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import store.common.Employee;
import store.common.Role;
import store.common.StoreException;
import store.part_1_client.ClientConnection;
import store.part_1_client.ClientMain;
import store.part_1_client.MenuSection;

/**
 * The "Reports" section of the client's main menu (requirement 7).
 * Shown only to an admin or a shift manager. It sends a REPORT_* line, shows the
 * report on the screen, and offers to open it in Notepad.
 * <p>
 * Part 1 adds it to the main menu with: {@code ClientMain.registerMenu(new ReportMenu());}
 */
public class ReportMenu implements MenuSection {
    /** Remembered from isAllowed (see EmployeeMenu). */
    private boolean admin;

    /** @return the title in the main menu */
    public String getTitle() {
        return "Reports";
    }

    /** Only an admin or a shift manager sees reports. */
    public boolean isAllowed(Role role, boolean admin) {
        this.admin = admin;
        return admin || role == Role.SHIFT_MANAGER;
    }

    /** The sub-menu loop. */
    public void run(Scanner in) {
        Employee me = ClientMain.getCurrentUser();
        while (true) {
            System.out.println();
            System.out.println("--- Reports ---");
            System.out.println("1. Sales by branch");
            System.out.println("2. Sales by product");
            System.out.println("3. Sales by category");
            System.out.println("4. Daily report");
            System.out.println("0. Back");
            int choice = EmployeeMenu.readInt(in, "Choice: ");
            try {
                String line;
                String fileName;
                if (choice == 0) {
                    return;
                } else if (choice == 1) {
                    line = "REPORT_BRANCH";
                    fileName = "sales-by-branch";
                } else if (choice == 2) {
                    line = "REPORT_PRODUCTS|" + readList(in, "SKUs separated by commas (Enter = all): ");
                    fileName = "sales-by-product";
                } else if (choice == 3) {
                    line = "REPORT_CATEGORIES|" + readList(in, "Categories separated by commas (Enter = all): ");
                    fileName = "sales-by-category";
                } else if (choice == 4) {
                    int branchId = (admin || me == null) ? EmployeeMenu.readInt(in, "Branch id: ") : me.getBranchId();
                    LocalDate date = readDate(in);
                    line = "REPORT_DAILY|" + branchId + "|" + date;
                    fileName = "daily-branch" + branchId + "-" + date;
                } else {
                    System.out.println("No such option.");
                    continue;
                }
                String reply = ClientConnection.getInstance().request(line);
                String text = reply.replace(';', '\n');     // the server joined lines with ';'
                System.out.println(text);
                System.out.print("Open in Notepad? (y/n): ");
                if (in.nextLine().trim().equalsIgnoreCase("y")) {
                    ReportViewer.saveAndOpen(fileName, text);
                }
            } catch (StoreException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    /**
     * Reads a list such as "SKU-101, SKU-201". Commas stay (they separate the values);
     * '|' and ';' become spaces (Team API format rules). Empty input means "all".
     */
    private static String readList(Scanner in, String prompt) {
        System.out.print(prompt);
        String[] parts = in.nextLine().replace('|', ' ').replace(';', ' ').split(",");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.trim().length() == 0) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(p.trim());
        }
        return sb.toString();
    }

    /** Reads a date yyyy-MM-dd; Enter means today (LocalDate, lecture 06). */
    private static LocalDate readDate(Scanner in) {
        while (true) {
            System.out.print("Date yyyy-MM-dd (Enter = today): ");
            String s = in.nextLine().trim();
            if (s.length() == 0) return LocalDate.now();
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("Please type a date like 2026-12-31.");
            }
        }
    }
}
