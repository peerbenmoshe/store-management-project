package store.part_1_client;

import store.common.Employee;
import store.common.Protocol;
import store.common.Role;
import store.common.StoreException;
import store.part_1_server.Server;

import java.io.IOException;
import java.util.Scanner;
import java.util.Vector;

/**
 * המחלקה הראשית של לקוח הקונסול.
 * מנהלת את רשימת סעיפי התפריט (MenuSection) ומציגה לכל עובד רק את מה שמותר לתפקיד שלו.
 */
public class ClientMain {
    private static final Vector<MenuSection> sections = new Vector<>();
    private static Employee currentUser;
    private static boolean currentUserAdmin;

    /**
     * רושם סעיף תפריט חדש מתוך אחד ממודולי המערכת.
     */
    public static void registerMenu(MenuSection section) {
        if (section != null) {
            sections.add(section);
        }
    }

    /**
     * מחזיר את העובד המחובר כרגע (נקבע לאחר התחברות מוצלחת).
     */
    public static Employee getCurrentUser() {
        return currentUser;
    }

    /**
     * שומר את פרטי המשתמש והרשאות האדמין לאחר התחברות (לשימוש חלק 2).
     */
    public static void setCurrentUser(Employee user, boolean admin) {
        currentUser = user;
        currentUserAdmin = admin;
    }

    /**
     * מחזיר true אם המשתמש המחובר כרגע הוא אדמין.
     */
    public static boolean isCurrentUserAdmin() {
        return currentUserAdmin;
    }

    /**
     * נקודת הכניסה הראשית להפעלת הלקוח.
     */
    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "localhost";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : Server.DEFAULT_PORT;

        ClientConnection conn = ClientConnection.getInstance();

        // מאזין להודעות מידע כלליות מהשרת (PUSH|INFO)
        conn.addPushListener(Protocol.PUSH_INFO, fields -> {
            String text = fields.length > 2 ? fields[2] : "";
            System.out.println("\n>>> [SERVER INFO] " + text);
        });

        // סעיף בדיקה עצמאי של חלק 1 - בודק תקשורת מול השרת עם פקודת PING
        registerMenu(new MenuSection() {
            @Override
            public String getTitle() {
                return "Check server connection (PING)";
            }

            @Override
            public boolean isAllowed(Role role, boolean admin) {
                return true;
            }

            @Override
            public void run(Scanner in) {
                try {
                    String reply = ClientConnection.getInstance().request(Protocol.CMD_PING);
                    System.out.println("Server reply: " + reply);
                } catch (StoreException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        });

        // רישום התפריטים של שאר חלקי הצוות (להסיר הערה לאחר מיזוג הענפים):
        // ClientMain.registerMenu(new AuthMenu());
        // ClientMain.registerMenu(new EmployeeMenu());
        // ClientMain.registerMenu(new InventoryMenu());
        // ClientMain.registerMenu(new CustomerMenu());
        // ClientMain.registerMenu(new ReportMenu());
        // ClientMain.registerMenu(new ChatMenu());

        try {
            conn.connect(host, port);
            System.out.println("Connected to server at " + host + ":" + port);
            runMenuLoop();
        } catch (IOException e) {
            System.err.println("Could not connect to server: " + e.getMessage());
        } finally {
            conn.disconnect();
            System.out.println("Disconnected.");
        }
    }

    // לולאת התפריט הראשי עם הגנה מקלט שגוי ופקודת help
    private static void runMenuLoop() {
        Scanner in = new Scanner(System.in);
        while (ClientConnection.getInstance().isConnected()) {
            Role role = (currentUser != null) ? currentUser.getRole() : null;
            Vector<MenuSection> allowed = new Vector<>();
            for (MenuSection section : sections) {
                if (section.isAllowed(role, currentUserAdmin)) {
                    allowed.add(section);
                }
            }

            System.out.println("\n=== MAIN MENU ===");
            for (int i = 0; i < allowed.size(); i++) {
                System.out.println((i + 1) + ". " + allowed.get(i).getTitle());
            }
            System.out.println("0. Exit (or type 'help')");
            System.out.print("Choose option: ");

            if (!in.hasNextLine()) {
                break;
            }
            String input = in.nextLine().trim();

            if (input.equalsIgnoreCase("help")) {
                System.out.println("Type the number of the menu item and press Enter. Type 0 to exit.");
                continue;
            }

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            if (choice == 0) {
                break;
            }
            if (choice < 1 || choice > allowed.size()) {
                System.out.println("No menu option with this number.");
                continue;
            }

            allowed.get(choice - 1).run(in);
        }
    }
}
