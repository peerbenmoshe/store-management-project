package store.part_2_auth;


import store.common.Protocol;
import store.common.Role;
import store.common.StoreException;
import store.part_1_client.ClientConnection;
import store.part_1_client.ClientMain;
import store.part_1_client.MenuSection;

import java.util.Scanner;

/** The "Log out and exit" option of the client's main menu. Shown only after a login. */
public class LogoutMenu implements MenuSection {

    /** @return the title in the main menu */
    @Override
    public String getTitle(){
        return "Log out and exit";
    }

    /** Allowed for every logged-in user. */
    @Override
    public boolean isAllowed(Role role, boolean admin){
        return role != null;
    }

    /**
     * Sends LOGOUT and closes the connection, which ends the program. It does not go back
     * to the login, because the chat of this program belongs to the user who logged in first.
     */
    @Override
    public void run(Scanner in) {
        try{
            ClientConnection.getInstance().request(Protocol.CMD_LOGOUT);
            System.out.println("You are logged out");
        } catch (StoreException e){
            System.out.println(e.getMessage());
        }
        ClientConnection.getInstance().disconnect();
    }
}
