package store.part_2_auth;

import store.part_1_client.ClientMain;

/** Adds the login, admin and logout options to the client's main menu. */
public class AuthMenu {

    /** Not used: all the methods are static. */
    private AuthMenu() {}

    /** Registers the menu options. The client calls it once, when it starts. */
    public static void register(){
        ClientMain.registerMenu(new LoginMenu());
        ClientMain.registerMenu(new AdminMenu());
        ClientMain.registerMenu(new LogoutMenu());
    }

    /**
     * Replaces the characters that separate fields with a space.
     *
     * @param text what the user typed
     * @return the text, safe to send to the server
     */
    static String clean(String text){
        return text.replace('|', ' ').replace(';', ' ').replace(',', ' ').trim();
    }
}
