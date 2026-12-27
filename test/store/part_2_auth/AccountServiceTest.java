package store.part_2_auth;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import store.common.UserAccount;

/** Tests AccountService: load, a bad line, and save. Uses its own folder, not the real data. */
public class AccountServiceTest {
    public static void main(String[] args) throws FileNotFoundException {
        File folder = new File("test-data");
        folder.mkdir();
        File users = new File(folder, "users.txt");
        File policy = new File(folder, "policy.txt");

        PrintWriter pw = new PrintWriter(users);
        pw.println("yossi,Shop2026x,1002,false");
        pw.println("this is a bad line");
        pw.println("admin,Admin2026,9000,true");
        pw.close();

        pw = new PrintWriter(policy);
        pw.println("8,true,true");
        pw.close();

        AccountService service = new AccountService("test-data");
        service.load();
        UserAccount yossi = service.findAccount("yossi");
        check("yossi was loaded", yossi != null && yossi.getEmployeeNumber() == 1002);
        check("the line after the bad line was loaded", service.findAccount("admin") != null);
        check("unknown user returns null", service.findAccount("nobody") == null);

        users.delete();
        policy.delete();
        service.save();
        check("save created users.txt", users.exists());
        check("save created policy.txt", policy.exists());

        AccountService second = new AccountService("test-data");
        second.load();
        check("yossi is there after save and load", second.findAccount("yossi") != null);
        check("admin is still admin", second.findAccount("admin").isAdmin());

        check("getInstance returns the same object",
                AccountService.getInstance() == AccountService.getInstance());

        users.delete();
        policy.delete();
        folder.delete();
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