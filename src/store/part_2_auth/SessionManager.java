package store.part_2_auth;


import store.common.Employee;
import store.common.LoginFailedException;
import store.part_1_server.ClientHandler;

import java.util.HashMap;
import java.util.Vector;

/**
 * Knows which employees are connected right now, and blocks a double login.
 * There is one SessionManager in the server (Singleton).
 */
public class SessionManager {
    private static SessionManager instance;

    /** The connected employees: employee number to connection. Used only in synchronized methods. */
    private final HashMap<Integer, ClientHandler> online = new  HashMap<Integer, ClientHandler>();

    /** Not public: the server uses getInstance, and only the tests create another one. */
    SessionManager() {}

    /** @return the single SessionManager of the server */
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Registers a login. The check and the registration are one locked step, so two
     * computers cannot log in with the same employee at the same moment.
     * The username and the password are checked before this call.
     *
     * @param c        the connection that logs in
     * @param employee the employee of the account
     * @param admin    true if the account is an admin
     * @throws LoginFailedException if this connection or this employee is already logged in
     */
    synchronized void login(ClientHandler c, Employee employee, boolean admin) throws LoginFailedException {
        if(c.getEmployee() != null){
            throw new LoginFailedException("You are already logged in. Please log out first.");
        }
        if(online.containsKey(employee.getEmployeeNumber())) {
            throw new LoginFailedException("This employee is already logged in from another computer.");
        }
        c.setEmployee(employee);
        c.setAdmin(admin);
        online.put(employee.getEmployeeNumber(), c);
    }

    /**
     * Removes a connection from the list. Does nothing if it is not logged in,
     * so it is safe to call it again when the client disconnects.
     *
     * @param c the connection that logs out
     */
    synchronized void logout(ClientHandler c) {
        Employee employee = c.getEmployee();
        if(employee == null) {
            return;
        }
        online.remove(employee.getEmployeeNumber());
        c.setEmployee(null);
        c.setAdmin(false);
    }

    /**
     * Checks if an employee is connected.
     *
     * @param employeeNumber the employee number
     * @return true if the employee is logged in now
     */
    public synchronized boolean isOnline(int employeeNumber) {
        return online.containsKey(employeeNumber);
    }

    /**
     * Lists the connected employees of one branch.
     *
     * @param branchId the branch
     * @return a new Vector, so the caller can loop over it without a lock
     */
    public synchronized Vector<Employee> getOnlineInBranch(int branchId) {
        Vector<Employee> result = new Vector<Employee>();
        for(ClientHandler c : online.values()){
            if(c.getEmployee().getBranchId() == branchId){
                result.add(c.getEmployee());
            }
        }
        return result;
    }

    /**
     * Finds the connection of an employee.
     *
     * @param employeeNumber the employee number
     * @return the connection, or null if the employee is offline
     */
    public synchronized ClientHandler getHandler(int employeeNumber) {
        return online.get(employeeNumber);
    }
}
