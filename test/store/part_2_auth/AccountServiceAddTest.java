package store.part_2_auth;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import store.common.InvalidInputException;

/** Tests AccountService: adding users and changing the policy. Uses its own folder. */
public class AccountServiceAddTest {
    public static void main(String[] args) throws FileNotFoundException {
        File folder = new File("test-data");
        folder.mkdir();
        File users = new File(folder, "users.txt");
        File policy = new File(folder, "policy.txt");

        AccountService service = new AccountService("test-data");
        check("a good user is added", canAdd(service, "yossi", "Shop2026x"));
        check("the same username is rejected", !canAdd(service, "yossi", "Other2026"));
        check("a weak password is rejected", !canAdd(service, "maya", "abc"));
        check("the rejected user was not added", service.findAccount("maya") == null);
        check("a comma in the username is rejected", !canAdd(service, "ma,ya", "Shop2026x"));
        check("| in the password is rejected", !canAdd(service, "maya", "Shop|2026x"));
        check("; in the password is rejected", !canAdd(service, "maya", "Shop;2026x"));
        check("an empty username is rejected", !canAdd(service, " ", "Shop2026x"));

        check("minimum length 0 is rejected", !canSetPolicy(service, 0));
        check("a new policy is accepted", canSetPolicy(service, 3));
        check("abc is allowed by the new policy", canAdd(service, "dan", "abc"));

        AccountService second = new AccountService("test-data");
        second.load();
        check("the new user was saved", second.findAccount("yossi") != null);
        check("the new policy was saved", canAdd(second, "shira", "abc"));

        PrintWriter pw = new PrintWriter(policy);
        pw.println("this is a bad line");
        pw.close();
        AccountService third = new AccountService("test-data");
        third.load();
        check("a bad policy file keeps the default policy", !canAdd(third, "avi", "abc"));

        users.delete();
        policy.delete();
        folder.delete();
    }

    /** Returns true if the service accepts the new user. */
    private static boolean canAdd(AccountService service, String username, String password) {
        try {
            service.addUser(username, password, 1002, false);
            return true;
        } catch (InvalidInputException e) {
            return false;
        }
    }

    /** Returns true if the service accepts a policy with this length and no other rules. */
    private static boolean canSetPolicy(AccountService service, int minLength) {
        try {
            service.setPolicy(minLength, false, false);
            return true;
        } catch (InvalidInputException e) {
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