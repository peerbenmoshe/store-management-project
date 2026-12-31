package store.part_2_auth;

import store.common.*;
import store.part_1_server.*;
import store.part_3_employees.EmployeeService;
import store.part_5_customers.Logger;
import store.part_6_chat.ChatMediator;

/**
 * Connects the login and permissions code to the server: registers its commands,
 * its files, and what to do when a client disconnects.
 */
public class AuthModule {

    /** Not used: all the methods are static. */
    private AuthModule() {}

    /** Registers the commands, the files and the disconnect action. The server calls it once, before it loads the files. */    public static void registerAll() {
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
        router.register(Protocol.CMD_USER_ADD, new CommandHandler() {
            @Override
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireAdmin(client);
                return addUser(fields);
            }
        });
        router.register(Protocol.CMD_POLICY_SET, new CommandHandler() {
            @Override
            public String handle(ClientHandler client, String[] fields) throws StoreException {
                Permissions.requireAdmin(client);
                return setPolicy(fields);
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

    /**
     * Handles USER_ADD|username|password|employeeNumber|admin.
     *
     * @param fields the command word and the four values
     * @return created
     * @throws StoreException if a value is not valid, or there is no such employee
     */
    private static String addUser(String[] fields) throws StoreException {
        if(fields.length != 5){
            throw new InvalidInputException("Please enter a username, a password, an employee number and admin.");
        }
        int employeeNumber = parseNumber("employee number", fields[3]);
        boolean admin = parseBoolean("admin", fields[4]);
        EmployeeService.getInstance().findByNumber(employeeNumber);
        AccountService.getInstance().addUser(fields[1], fields[2], employeeNumber, admin);
        return "created";
    }

    /**
     * Handles POLICY_SET|minLength|needDigit|needLetter.
     *
     * @param fields the command word and the three values
     * @return saved
     * @throws StoreException if a value is not valid
     */
    private static String setPolicy(String[] fields) throws StoreException {
        if(fields.length != 4){
            throw new InvalidInputException("Please enter a minimum length, need digit and need letter.");
        }
        int minLength = parseNumber("minimum length", fields[1]);
        boolean needDigit = parseBoolean("need digit", fields[2]);
        boolean needLetter = parseBoolean("need letter", fields[3]);
        AccountService.getInstance().setPolicy(minLength, needDigit, needLetter);
        return "saved";
    }

    /** Turns text into a whole number, or throws a clear message. */
    private static int parseNumber(String fieldName, String text) throws InvalidInputException{
        try{
            return Integer.parseInt(text.trim());
        }catch (NumberFormatException e){
            throw new InvalidInputException("The " + fieldName + " must be a whole number.");
        }
    }

    /** Turns "true" or "false" into a boolean. Any other text is an error, not false. */
    private static boolean parseBoolean(String fieldName, String text) throws InvalidInputException{
        String value = text.trim();
        if (value.equals("true")){
            return true;
        }
        if (value.equals("false")){
            return false;
        }
        throw new InvalidInputException("The value of " + fieldName + " must be true or false.");
    }
}
