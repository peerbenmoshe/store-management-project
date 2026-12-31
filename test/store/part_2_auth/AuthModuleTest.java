package store.part_2_auth;

import store.common.StoreException;
import store.part_1_server.ClientHandler;
import store.part_1_server.RequestRouter;
import store.part_3_employees.EmployeeService;

/** Tests LOGIN and LOGOUT with the seed files in data. It only reads users.txt and employees.txt. */
public class AuthModuleTest {
    public static void main(String[] args) {
        AuthModule.registerAll();
        AccountService.getInstance().load();
        EmployeeService.getInstance().load();

        ClientHandler first = new ClientHandler(null);    // no network in this test
        ClientHandler second = new ClientHandler(null);

        check("a wrong password is refused",
                send(first, "LOGIN|yossi|wrong").equals("ERROR|Wrong username or password."));
        check("an unknown user gets the same message",
                send(first, "LOGIN|nobody|Shop2026").equals("ERROR|Wrong username or password."));
        check("a missing password is refused", send(first, "LOGIN|yossi").startsWith("ERROR|"));
        check("LOGOUT before a login is refused", send(first, "LOGOUT").startsWith("ERROR|"));

        check("a good login returns the employee",
                send(first, "LOGIN|yossi|Shop2026").equals("OK|1002|Yossi Cohen|1|CASHIER|false"));
        check("the same user from a second computer is refused",
                send(second, "LOGIN|yossi|Shop2026").startsWith("ERROR|"));
        check("another user can log in",
                send(second, "LOGIN|dan|Shop2026").equals("OK|2001|Dan Mizrahi|2|SHIFT_MANAGER|false"));

        check("LOGOUT returns bye", send(first, "LOGOUT").equals("OK|bye"));
        check("yossi can log in again after LOGOUT", send(first, "LOGIN|yossi|Shop2026").startsWith("OK|"));

        AuthModule.logout(first);    // what the server calls when a client disconnects
        check("a disconnect removes yossi", !SessionManager.getInstance().isOnline(1002));
        check("dan is still online", SessionManager.getInstance().isOnline(2001));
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