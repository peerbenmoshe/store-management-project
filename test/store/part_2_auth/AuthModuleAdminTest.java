package store.part_2_auth;

import java.io.File;
import store.common.Employee;
import store.common.Role;
import store.common.StoreException;
import store.part_1_server.ClientHandler;
import store.part_1_server.RequestRouter;
import store.part_3_employees.EmployeeService;

/** Tests USER_ADD and POLICY_SET. Uses its own folder for users.txt and policy.txt. */
public class AuthModuleAdminTest {
    public static void main(String[] args) {
        File folder = new File("test-data");
        folder.mkdir();
        AccountService.setDataFolder("test-data");
        AuthModule.registerAll();
        EmployeeService.getInstance().load();

        ClientHandler guest = new ClientHandler(null);    // no network in this test
        ClientHandler manager = connect(1001, false);
        ClientHandler admin = connect(9000, true);

        check("a guest may not add a user", !works(guest, "USER_ADD|yossi|Shop2026|1002|false"));
        check("a shift manager may not add a user", !works(manager, "USER_ADD|yossi|Shop2026|1002|false"));
        check("an admin adds a user", send(admin, "USER_ADD|yossi|Shop2026|1002|false").equals("OK|created"));
        check("the new user can log in", works(guest, "LOGIN|yossi|Shop2026"));

        check("a username that is taken is refused", !works(admin, "USER_ADD|yossi|Shop2026|1003|false"));
        check("an unknown employee is refused", !works(admin, "USER_ADD|dan|Shop2026|7777|false"));
        check("a weak password is refused", !works(admin, "USER_ADD|dan|abc|2001|false"));
        check("a bad employee number is refused", !works(admin, "USER_ADD|dan|Shop2026|xyz|false"));
        check("a bad admin value is refused", !works(admin, "USER_ADD|dan|Shop2026|2001|maybe"));
        check("a missing value is refused", !works(admin, "USER_ADD|dan|Shop2026"));

        check("a shift manager may not change the policy", !works(manager, "POLICY_SET|3|false|false"));
        check("a minimum length of 0 is refused", !works(admin, "POLICY_SET|0|false|false"));
        check("an admin changes the policy", send(admin, "POLICY_SET|3|false|false").equals("OK|saved"));
        check("abc is allowed by the new policy", works(admin, "USER_ADD|dan|abc|2001|false"));

        new File(folder, "users.txt").delete();
        new File(folder, "policy.txt").delete();
        folder.delete();
    }

    /** Returns a connection that is already logged in. */
    private static ClientHandler connect(int employeeNumber, boolean admin) {
        ClientHandler c = new ClientHandler(null);
        c.setEmployee(new Employee("123456782", "Test User", "0521111111", "10012345", 1,
                employeeNumber, Role.SHIFT_MANAGER));
        c.setAdmin(admin);
        return c;
    }

    /** Returns true if the server accepts the line. Prints the message if it does not. */
    private static boolean works(ClientHandler client, String line) {
        String reply = send(client, line);
        if (reply.startsWith("ERROR|")) {
            System.out.println("Message: " + reply);
            return false;
        }
        return true;
    }

    /** Sends one line to the router and returns the reply, as the server does. */
    private static String send(ClientHandler client, String line) {
        try {
            return "OK|" + RequestRouter.getInstance().route(client, line);
        } catch (StoreException e) {
            return "ERROR|" + e.getMessage();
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