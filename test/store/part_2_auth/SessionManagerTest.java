package store.part_2_auth;

import store.common.Employee;
import store.common.LoginFailedException;
import store.common.Role;
import store.part_1_server.ClientHandler;

/** Tests SessionManager: login, double login, logout, and 10 threads at the same moment. */
public class SessionManagerTest {
    public static void main(String[] args) throws InterruptedException {
        Employee yossi = new Employee("234567891", "Yossi Cohen", "0522222222", "10023456", 1, 1002, Role.CASHIER);
        Employee dan = new Employee("456789123", "Dan Mizrahi", "0524444444", "20012345", 2, 2001, Role.SHIFT_MANAGER);

        SessionManager sessions = new SessionManager();
        ClientHandler first = new ClientHandler(null);    // no network in this test
        ClientHandler second = new ClientHandler(null);

        check("yossi is offline at the start", !sessions.isOnline(1002));
        check("the first login works", canLogin(sessions, first, yossi));
        check("yossi is online", sessions.isOnline(1002));
        check("the connection knows its employee", first.getEmployee() == yossi);
        check("a login from a second computer is blocked", !canLogin(sessions, second, yossi));
        check("the blocked connection has no employee", second.getEmployee() == null);
        check("a second login on the same connection is blocked", !canLogin(sessions, first, dan));

        check("another employee can log in", canLogin(sessions, second, dan));
        check("branch 1 has one employee online", sessions.getOnlineInBranch(1).size() == 1);
        check("branch 3 has nobody online", sessions.getOnlineInBranch(3).size() == 0);
        check("getHandler finds the connection", sessions.getHandler(2001) == second);
        check("getHandler returns null when offline", sessions.getHandler(3001) == null);

        sessions.logout(first);
        check("yossi is offline after logout", !sessions.isOnline(1002));
        sessions.logout(first);
        check("a second logout does no harm", sessions.isOnline(2001));
        check("yossi can log in again", canLogin(sessions, first, yossi));

        SessionManager empty = new SessionManager();
        LoginThread[] threads = new LoginThread[10];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new LoginThread(empty, yossi);
        }
        for (int i = 0; i < threads.length; i++) {
            threads[i].start();
        }
        int successes = 0;
        for (int i = 0; i < threads.length; i++) {
            threads[i].join();
            if (threads[i].success) {
                successes++;
            }
        }
        check("only 1 of 10 threads logged in", successes == 1);
    }

    /** One computer that tries to log in. */
    private static class LoginThread extends Thread {
        private final SessionManager sessions;
        private final Employee employee;
        private boolean success;

        LoginThread(SessionManager sessions, Employee employee) {
            this.sessions = sessions;
            this.employee = employee;
        }

        @Override
        public void run() {
            success = canLogin(sessions, new ClientHandler(null), employee);
        }
    }

    /** Returns true if the login works. */
    private static boolean canLogin(SessionManager sessions, ClientHandler c, Employee employee) {
        try {
            sessions.login(c, employee, false);
            return true;
        } catch (LoginFailedException e) {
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