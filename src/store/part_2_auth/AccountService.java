package store.part_2_auth;

import store.common.InvalidInputException;
import store.common.UserAccount;
import store.part_1_server.Persistable;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Scanner;

public class AccountService implements Persistable {
    private static AccountService instance;

    private final File usersFile;
    private final File policyFile;
    private final HashMap<String, UserAccount> accounts = new HashMap<String, UserAccount>();
    private PasswordPolicy policy = new PasswordPolicy(8, true, true);

    /**
     * Not public: the server uses getInstance, and only the tests use another folder.
     *
     * @param folder the folder of users.txt and policy.txt
     */
    AccountService(String folder) {
        this.usersFile = new File(folder, "users.txt");
        this.policyFile = new File(folder, "policy.txt");
    }

    /** @return the single AccountService of the server */
    public static synchronized AccountService getInstance() {
        if (instance == null) {
            instance = new AccountService("data");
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


}