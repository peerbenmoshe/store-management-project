package store.part_2_auth;

import store.common.Employee;
import store.common.PermissionDeniedException;
import store.common.Role;
import store.part_1_server.ClientHandler;

/** Tests Permissions: login, admin and roles. */
public class PermissionsTest {
    public static void main(String[] args) {
        ClientHandler guest = new ClientHandler(null);    // no network in this test
        ClientHandler cashier = connect(1002, Role.CASHIER, false);
        ClientHandler manager = connect(1001, Role.SHIFT_MANAGER, false);
        ClientHandler admin = connect(9000, Role.SHIFT_MANAGER, true);

        check("requireLogin blocks a guest", !passesLogin(guest));
        check("requireLogin allows a cashier", passesLogin(cashier));

        check("requireAdmin blocks a guest", !passesAdmin(guest));
        check("requireAdmin blocks a shift manager", !passesAdmin(manager));
        check("requireAdmin allows an admin", passesAdmin(admin));

        check("restock blocks a guest", !passesRole(guest, Role.SHIFT_MANAGER));
        check("restock blocks a cashier", !passesRole(cashier, Role.SHIFT_MANAGER));
        check("restock allows a shift manager", passesRole(manager, Role.SHIFT_MANAGER));
        check("a list of roles allows a cashier", passesRole(cashier, Role.SELLER, Role.CASHIER));
    }

    /** Returns a connection that is already logged in. */
    private static ClientHandler connect(int employeeNumber, Role role, boolean admin) {
        ClientHandler c = new ClientHandler(null);
        c.setEmployee(new Employee("123456782", "Test User", "0521111111", "10012345", 1, employeeNumber, role));
        c.setAdmin(admin);
        return c;
    }

    /** Returns true if requireLogin allows the connection. */
    private static boolean passesLogin(ClientHandler c) {
        try {
            Permissions.requireLogin(c);
            return true;
        } catch (PermissionDeniedException e) {
            return false;
        }
    }

    /** Returns true if requireAdmin allows the connection. */
    private static boolean passesAdmin(ClientHandler c) {
        try {
            Permissions.requireAdmin(c);
            return true;
        } catch (PermissionDeniedException e) {
            return false;
        }
    }

    /** Returns true if requireRole allows the connection. */
    private static boolean passesRole(ClientHandler c, Role... allowed) {
        try {
            Permissions.requireRole(c, allowed);
            return true;
        } catch (PermissionDeniedException e) {
            System.out.println("Message: " + e.getMessage());
            return false;
        }
    }

    /** Prints PASS or FAIL for one test. */
    private static void check(String name, boolean ok) {
        if (ok) {
            System.out.println("PASS: " + name);
        } else {
            System.out.println("FAIL: " + name);
        }
    }
}