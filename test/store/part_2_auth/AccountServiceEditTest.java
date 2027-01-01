package store.part_2_auth;

import java.io.File;
import store.common.InvalidInputException;
import store.common.NotFoundException;
import store.common.StoreException;

/** Tests AccountService: editing and blocking users. Uses its own folder. */
public class AccountServiceEditTest {
    public static void main(String[] args) throws InvalidInputException, NotFoundException {
        File folder = new File("test-data");
        folder.mkdir();
        File blockedFile = new File(folder, "blocked.txt");

        AccountService service = new AccountService("test-data");
        service.addUser("yossi", "Shop2026", 1002, false);

        check("an existing user is edited", canUpdate(service, "yossi", "Better2026"));
        check("the new password was saved", service.findAccount("yossi").getPassword().equals("Better2026"));
        check("a weak password is refused", !canUpdate(service, "yossi", "abc"));
        check("the old password stays after a refusal",
                service.findAccount("yossi").getPassword().equals("Better2026"));
        check("an unknown user cannot be edited", !canUpdate(service, "nobody", "Better2026"));
        check("the unknown user was not created", service.findAccount("nobody") == null);

        check("a new user is not blocked", !service.isBlocked("yossi"));
        check("an existing user is blocked", canBlock(service, "yossi", true) && service.isBlocked("yossi"));
        check("an unknown user cannot be blocked", !canBlock(service, "nobody", true));

        AccountService second = new AccountService("test-data");
        second.load();
        check("the block is there after load", second.isBlocked("yossi"));
        check("the edit is there after load", second.findAccount("yossi").getPassword().equals("Better2026"));

        check("the block is removed", canBlock(second, "yossi", false) && !second.isBlocked("yossi"));
        check("blocked.txt is deleted when nobody is blocked", !blockedFile.exists());

        new File(folder, "users.txt").delete();
        new File(folder, "policy.txt").delete();
        folder.delete();
    }

    /** Returns true if the service accepts the new password. */
    private static boolean canUpdate(AccountService service, String username, String password) {
        try {
            service.updateUser(username, password, 1002, false);
            return true;
        } catch (StoreException e) {
            return false;
        }
    }

    /** Returns true if the service accepts the change. */
    private static boolean canBlock(AccountService service, String username, boolean block) {
        try {
            service.setBlocked(username, block);
            return true;
        } catch (StoreException e) {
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