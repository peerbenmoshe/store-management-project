package store.part_2_auth;

import store.common.*;
import store.part_1_server.*;
import store.part_3_employees.EmployeeService;
import store.part_5_customers.Logger;
import store.part_6_chat.ChatMediator;

/**
 * Connects Part 2 to the server: registers its commands, its files, and what to do
 * when a client disconnects.
 */
public class AuthModule {

    /** Not used: all the methods are static. */
    private AuthModule() {}

    /** Registers everything of Part 2. The server calls it once, before it loads the files. */
    public static void registerAll() {
        DataStore.getInstance().register(AccountService.getInstance());

        RequestRouter router = RequestRouter.getInstance();
        router.register(Protocol.CMD_LOGIN, new CommandHandler() {
            @Override
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                return login(client, fields);
            }
        });

        router.register(Protocol.CMD_LOGOUT, new CommandHandler() {
            @Override
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireLogin(client);
                logout(client);
                return "bye";
            }
        });

        Server.addDisconnectListener(new Server.DisconnectListener() {
            @Override
            public void onDisconnect(ClientHandler client) {
                logout(client);
            }
        });
    }

    /**
     * Handles LOGIN|username|password.
     *
     * @param client the connection that logs in
     * @param fields the command word, the username and the password
     * @return employeeNumber|fullName|branchId|role|admin
     * @throws StoreException if the login is refused
     */
    private static String login(ClientHandler client, String[] fields) throws StoreException {
        if (fields.length != 3){
            throw new InvalidInputException("Please enter a username and a password.");
        }
        UserAccount account = AccountService.getInstance().findAccount(fields[1].trim());
        if (account == null || !account.getPassword().equals(fields[2])){
            throw new LoginFailedException("Wrong username or password.");
        }
        Employee employee = findEmployee(account);
        SessionManager.getInstance().login(client, employee, account.isAdmin());

        ChatMediator.getInstance().userOnline(employee);
        Logger.getInstance().log(LogType.LOGIN, "Login: " + employee.getEmployeeNumber() + " " + employee.getFullName());
        return employee.getEmployeeNumber() + Protocol.DELIM + employee.getFullName()
                + Protocol.DELIM + employee.getBranchId() + Protocol.DELIM + employee.getRole().name()
                + Protocol.DELIM + account.isAdmin();
    }

    /** Finds the employee of an account. A missing employee is a clear login failure. */
    private static Employee findEmployee(UserAccount account) throws LoginFailedException {
        try{
            return EmployeeService.getInstance().findByNumber(account.getEmployeeNumber());
        } catch (NotFoundException e){
            throw new LoginFailedException("This user is not linked to an employee. Please contact the admin.");
        }
    }

    /**
     * Logs out a connection, after LOGOUT or when the client disconnects.
     * Does nothing if the connection is not logged in.
     *
     * @param client the connection that leaves
     */
    static void logout(ClientHandler client) {
        Employee employee = client.getEmployee();
        if (employee == null) {
            return;
        }
        ChatMediator.getInstance().userOffline(employee);
        SessionManager.getInstance().logout(client);
        Logger.getInstance().log(LogType.LOGIN, "Logout: " + employee.getEmployeeNumber() + " " + employee.getFullName());
    }
}
