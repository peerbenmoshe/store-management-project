package store.part_2_auth;

import store.common.InvalidInputException;
import store.common.NotFoundException;
import store.common.UserAccount;
import store.part_1_server.Persistable;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

/**
 * Keeps all the user accounts and the password policy, and their files.
 * There is one AccountService in the server (Singleton).
 */
public class AccountService implements Persistable {
    private static String dataFolder = "data";
    private static AccountService instance;

    private final File usersFile;
    private final File policyFile;
    private final File blockedFile;
    private final HashMap<String, UserAccount> accounts = new HashMap<String, UserAccount>();
    private final HashSet<String> blocked = new HashSet<String>();
    private PasswordPolicy policy = new PasswordPolicy(8, true, true);

    /**
     * Not public: the server uses getInstance, and only the tests use another folder.
     *
     * @param folder the folder of users.txt and policy.txt
     */
    AccountService(String folder) {
        this.usersFile = new File(folder, "users.txt");
        this.policyFile = new File(folder, "policy.txt");
        this.blockedFile = new File(folder, "blocked.txt");
    }

    /**
     * For the tests only: makes getInstance use another folder. Call it before getInstance.
     *
     * @param folder the folder to use instead of data
     */
    static synchronized void setDataFolder(String folder) {
        dataFolder = folder;
    }

    /** @return the single AccountService of the server */
    public static synchronized AccountService getInstance() {
        if (instance == null) {
            instance = new AccountService(dataFolder);
        }
        return instance;
    }

    /**
     * Finds an account by username.
     *
     * @param username the login name
     * @return the account, or null if there is no such user
     */
    public synchronized UserAccount findAccount(String username){
        return accounts.get(username);
    }

    /** Loads the accounts and the policy from their files. */
    @Override
    public synchronized void load(){
        loadUsers();
        loadPolicy();
        loadBlocked();
    }

    /** Saves the accounts and the policy to their files. */
    @Override
    public synchronized void save(){
        try{
            PrintWriter pw = new PrintWriter(usersFile);
            for(UserAccount account : accounts.values()){
                account.save(pw);
            }
            pw.close();

            pw = new PrintWriter(policyFile);
            policy.save(pw);
            pw.close();
            saveBlocked();
        }catch(FileNotFoundException e){
            System.out.println("Could not save the users: " + e.getMessage());
        }
    }

    /** Reads users.txt line by line. A bad line is reported and skipped. */
    private void loadUsers() {
        try{
            Scanner sc = new Scanner(usersFile);
            accounts.clear();
            while(sc.hasNextLine()) {
                try{
                    UserAccount account = new UserAccount(sc);
                    accounts.put(account.getUsername(), account);
                }catch(InvalidInputException e){
                    System.out.println("Skipped a line in users.txt: " + e.getMessage());
                }
            }
            sc.close();
        }catch(FileNotFoundException e){
            System.out.println("users.txt was not found. Starting without users.");
        }
    }

    /** Reads policy.txt. If it is missing or bad, the current policy stays. */
    private void loadPolicy() {
        try {
            Scanner sc = new Scanner(policyFile);
            try{
                if (sc.hasNextLine()) {
                    policy = new PasswordPolicy(sc);
                }
            }finally {
                sc.close();
            }
        }catch (FileNotFoundException e) {
            System.out.println("policy.txt was not found. Using the default policy.");
        }catch (InvalidInputException e){
            System.out.println("Using the default policy: " + e.getMessage());
        }
    }

    /**
     * Adds a new user and saves the files.
     * The caller checks first that the employee exists (EmployeeService.findByNumber).
     *
     * @param username       the login name; must be free
     * @param password       the password; must pass the password policy
     * @param employeeNumber the number of the linked employee
     * @param admin          true if the new user is an admin
     * @throws InvalidInputException if the username is taken, or a value is not valid
     */
    public synchronized void addUser(String username, String password, int employeeNumber, boolean admin) throws InvalidInputException {
        checkText("username", username);
        checkText("password", password);
        String name = username.trim();
        if(accounts.containsKey(name)){
            throw new InvalidInputException("The username " + name + " is already taken.");
        }
        policy.check(password);

        accounts.put(name, new UserAccount(name, password, employeeNumber, admin));
        save();
    }

    /**
     * Replaces the password policy and saves the files. Existing passwords are not checked again.
     *
     * @param minLength  the minimum number of characters, at least 1
     * @param needDigit  true if a password must have at least one digit
     * @param needLetter true if a password must have at least one letter
     * @throws InvalidInputException if minLength is less than 1
     */
    public synchronized void setPolicy(int minLength, boolean needDigit, boolean needLetter) throws InvalidInputException {
        if(minLength < 1) {
            throw new InvalidInputException("The minimum password length must be at least 1.");
        }
        policy = new PasswordPolicy(minLength, needDigit, needLetter);
        save();
    }

    /**
     * Replaces the details of an existing user and saves the files. The username cannot change.
     * The caller checks first that the employee exists (EmployeeService.findByNumber).
     *
     * @param username       the user to edit
     * @param password       the password; a new one must pass the password policy     * @param employeeNumber the number of the linked employee
     * @param admin          true if the user is an admin
     * @throws NotFoundException     if there is no such user
     * @throws InvalidInputException if the password is not valid
     */
    public synchronized void updateUser(String username, String password, int employeeNumber, boolean admin)
            throws NotFoundException, InvalidInputException {
        String name = username.trim();
        checkExists(name);
        if (!password.equals(accounts.get(name).getPassword())) {
            checkText("password", password);
            policy.check(password);
        }

        accounts.put(name, new UserAccount(name, password, employeeNumber, admin));
        save();
    }

    /**
     * Blocks a user, or removes the block, and saves the files. A blocked user cannot log in.
     *
     * @param username the user to change
     * @param block    true to block, false to remove the block
     * @throws NotFoundException if there is no such user
     */
    public synchronized void setBlocked(String username, boolean block) throws NotFoundException {
        String name = username.trim();
        checkExists(name);
        if (block) {
            blocked.add(name);
        } else {
            blocked.remove(name);
        }
        save();
    }

    /**
     * Checks if a user is blocked.
     *
     * @param username the login name
     * @return true if the user is blocked
     */
    public synchronized boolean isBlocked(String username) {
        return blocked.contains(username);
    }

    /** Throws if there is no user with this name. */
    private void checkExists(String name) throws NotFoundException {
        if (!accounts.containsKey(name)) {
            throw new NotFoundException("There is no user with the name " + name + ".");
        }
    }

    /** Reads blocked.txt: one username in each line. No file means that nobody is blocked. */
    private void loadBlocked() {
        blocked.clear();
        if (!blockedFile.exists()) {
            return;
        }
        try {
            Scanner sc = new Scanner(blockedFile);
            while (sc.hasNextLine()) {
                blocked.add(sc.nextLine().trim());
            }
            sc.close();
        } catch (FileNotFoundException e) {
            System.out.println("Could not read blocked.txt: " + e.getMessage());
        }
    }

    /** Writes blocked.txt, or deletes it if nobody is blocked. */
    private void saveBlocked() throws FileNotFoundException {
        if (blocked.isEmpty()) {
            blockedFile.delete();
            return;
        }
        PrintWriter pw = new PrintWriter(blockedFile);
        for (String name : blocked) {
            pw.println(name);
        }
        pw.close();
    }

    /** Rejects an empty value, and the characters that separate fields in the files and the protocol. */
    private void checkText(String fieldName, String value) throws InvalidInputException {
        if(value.trim().isEmpty()) {
            throw new InvalidInputException("The " + fieldName + " cannot be empty.");
        }
        if(value.contains(",") || value.contains("|") || value.contains(";")){
            throw new InvalidInputException("The " + fieldName + " cannot contain a comma, | or ;.");
        }
    }
}