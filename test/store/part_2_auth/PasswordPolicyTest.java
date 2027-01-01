package store.part_2_auth;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;
import store.common.InvalidInputException;

/** Tests PasswordPolicy: the three rules, and save and load. */
public class PasswordPolicyTest {
    public static void main(String[] args) throws FileNotFoundException, InvalidInputException {
        PasswordPolicy policy = new PasswordPolicy(8, true, true);
        check("good password", isGood(policy, "Shop2026x"));
        check("exactly 8 characters", isGood(policy, "Shop2026"));
        check("too short", !isGood(policy, "abc"));
        check("no digit", !isGood(policy, "ShopShop"));
        check("no letter", !isGood(policy, "12345678"));

        PasswordPolicy easy = new PasswordPolicy(3, false, false);
        check("easy policy allows abc", isGood(easy, "abc"));

        File file = new File("policy-test.txt");
        PrintWriter pw = new PrintWriter(file);
        policy.save(pw);
        pw.close();

        Scanner sc = new Scanner(file);
        PasswordPolicy loaded = new PasswordPolicy(sc);
        sc.close();
        file.delete();

        check("loaded policy accepts a good password", isGood(loaded, "Shop2026x"));
        check("loaded policy rejects a short password", !isGood(loaded, "abc"));
        check("loaded policy rejects no digit", !isGood(loaded, "ShopShop"));
    }

    /** Returns true if the policy accepts the password. */
    private static boolean isGood(PasswordPolicy policy, String password) {
        try {
            policy.check(password);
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