package store.part_2_auth;

import java.io.File;

import store.common.*;
import store.part_1_server.ClientHandler;
import store.part_1_server.RequestRouter;
import store.part_3_employees.EmployeeService;

/** Tests USER_UPDATE and USER_BLOCK. Uses its own folder for the files of the users. */
public class AuthModuleEditTest {
    public static void main(String[] args) throws InvalidInputException {
        File folder = new File("test-data");
        folder.mkdir();
        AccountService.setDataFolder("test-data");
        AuthModule.registerAll();
        EmployeeService.getInstance().load();
        AccountService.getInstance().addUser("yossi", "Shop2026", 1002, false);
        AccountService.getInstance().addUser("admin", "Admin2026", 9000, true);

        ClientHandler guest = new ClientHandler(null);    // no network in this test
        ClientHandler manager = connect(1001, false);
        ClientHandler admin = connect(9000, true);

        check("a shift manager may not edit a user", !works(manager, "USER_UPDATE|yossi|Better2026|1002|false"));
        check("an admin edits a user",
                send(admin, "USER_UPDATE|yossi|Better2026|1002|false").equals("OK|updated"));
        check("the old password does not work", !works(guest, "LOGIN|yossi|Shop2026"));
        check("the new password works", works(guest, "LOGIN|yossi|Better2026") && works(guest, "LOGOUT"));
        check("an unknown user is refused", !works(admin, "USER_UPDATE|nobody|Better2026|1002|false"));
        check("an unknown employee is refused", !works(admin, "USER_UPDATE|yossi|Better2026|7777|false"));
        check("only the employee number is changed", works(admin, "USER_UPDATE|yossi||1003|"));
        UserAccount yossi = AccountService.getInstance().findAccount("yossi");
        check("the empty values stay as they were",
                yossi.getPassword().equals("Better2026") && yossi.getEmployeeNumber() == 1003 && !yossi.isAdmin());
        works(admin, "POLICY_SET|20|true|true");
        check("a password that did not change is not checked again", works(admin, "USER_UPDATE|yossi||1002|"));
        check("a shift manager may not block a user", !works(manager, "USER_BLOCK|yossi|true"));
        check("an admin blocks a user", send(admin, "USER_BLOCK|yossi|true").equals("OK|saved"));
        check("a blocked user cannot log in", !works(guest, "LOGIN|yossi|Better2026"));
        check("an admin removes the block", works(admin, "USER_BLOCK|yossi|false"));
        check("the user can log in again", works(guest, "LOGIN|yossi|Better2026"));

        check("an admin cannot block himself", !works(admin, "USER_BLOCK|admin|true"));
        check("an admin cannot remove his own permission", !works(admin, "USER_UPDATE|admin|Admin2027|9000|false"));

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