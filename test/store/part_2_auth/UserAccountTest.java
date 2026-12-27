package store.part_2_auth;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;
import store.common.InvalidInputException;
import store.common.UserAccount;

/** Tests UserAccount: save, load, equals and a bad line. */
public class UserAccountTest {
    public static void main(String[] args) throws FileNotFoundException, InvalidInputException {
        UserAccount yossi = new UserAccount("yossi", "Shop2026x", 1002, false);
        UserAccount admin = new UserAccount("admin", "Admin2026", 9000, true);

        File file = new File("users-test.txt");
        PrintWriter pw = new PrintWriter(file);
        yossi.save(pw);
        admin.save(pw);
        pw.close();

        Scanner sc = new Scanner(file);
        UserAccount yossi2 = new UserAccount(sc);
        UserAccount admin2 = new UserAccount(sc);
        sc.close();
        file.delete();

        check("username", yossi2.getUsername().equals("yossi"));
        check("password", yossi2.getPassword().equals("Shop2026x"));
        check("employee number", yossi2.getEmployeeNumber() == 1002);
        check("yossi is not admin", !yossi2.isAdmin());
        check("admin is admin", admin2.isAdmin());
        check("same user is equal", yossi.equals(yossi2));
        check("same user, same hashCode", yossi.hashCode() == yossi2.hashCode());
        check("different users are not equal", !yossi.equals(admin));

        try {
            new UserAccount(new Scanner("yossi,Shop2026x"));
            check("bad line is rejected", false);
        } catch (InvalidInputException e) {
            check("bad line is rejected", true);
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