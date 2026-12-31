package store.part_2_auth;

import store.common.Employee;
import store.common.Protocol;
import store.common.Role;
import store.common.StoreException;
import store.part_1_client.ClientConnection;
import store.part_1_client.ClientMain;
import store.part_1_client.MenuSection;

import java.util.Scanner;

/** The "Log in" option of the client's main menu. Shown only before a login. */
public class LoginMenu implements MenuSection {

    /** @return the title in the main menu */
    @Override
    public String getTitle(){
        return "Log in";
    }

    /** Allowed only when nobody is logged in: the role is null before a login. */
    @Override
    public boolean isAllowed(Role role, boolean admin){
        return role == null;
    }

    /** Asks for a username and a password, and sends LOGIN to the server. */
    @Override
    public void run(Scanner in){
        System.out.print("Username: ");
        String username = AuthMenu.clean(in.nextLine());
        System.out.print("Password: ");
        String password = AuthMenu.clean(in.nextLine());

        try {
            String reply = ClientConnection.getInstance().request(
                    Protocol.build(Protocol.CMD_LOGIN, username, password));
            saveUser(reply);
        }catch (StoreException e){
            System.out.println(e.getMessage());
        }
    }

    /**
     * Remembers who logged in, so the main menu can show the right options.
     *
     * @param reply employeeNumber|fullName|branchId|role|admin
     */
    private void saveUser(String reply){
        String[] f = Protocol.split(reply);
        int employeeNumber = Integer.parseInt(f[0]);
        int branchId = Integer.parseInt(f[2]);
        Role role = Role.valueOf(f[3]);
        boolean admin = Boolean.parseBoolean(f[4]);

        Employee user = new Employee("", f[1], "", "", branchId, employeeNumber, role);
        ClientMain.setCurrentUser(user, admin);
        System.out.println("Welcome, " + f[1] + " (" + role.getDisplayName() + ", branch " + branchId + ").");
    }
}
