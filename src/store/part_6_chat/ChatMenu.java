package store.part_6_chat;

import java.util.Scanner;
import java.util.Vector;

import store.common.Role;
import store.part_1_client.ClientMain;
import store.part_1_client.MenuSection;

/** The "Chat" section of the client's main menu. */
public class ChatMenu implements MenuSection {

    /** Adds the Chat section to the main menu. The client calls it once, when it starts. */
    public static void register() {
        ClientMain.registerMenu(new ChatMenu());
    }

    public String getTitle() { return "Chat"; }

    /**
     * Hidden before login. After login it also starts the chat once: drawing the main menu is
     * the first client step after a login that reaches this part without a Team API change.
     */
    public boolean isAllowed(Role role, boolean admin) {
        if (role == null) return false;
        ChatClient.getInstance().startOnce();
        return true;
    }

    public void run(Scanner in) {
        ChatClient chat = ChatClient.getInstance();
        while (true) {
            System.out.println("\n=== Chat ===");
            System.out.println("1. Chat with a branch");
            System.out.println("2. Go to my chat");
            System.out.println("3. Call back (" + chat.getCallbacks().size() + " waiting)");
            if (chat.isManager()) {
                System.out.println("4. Open chats in my branch");
                System.out.println("5. Join a chat");
            }
            System.out.println("0. Back");
            String choice = in.nextLine().trim();
            switch (choice) {
                case "0": {return;}

                case "1": {
                    System.out.println("Enter branch number: ");
                    int branchId;
                    try {
                        branchId = Integer.parseInt(in.nextLine().trim());
                    }
                    catch (NumberFormatException e) {
                        System.out.println("Please type a number");
                        break;
                    }
                    chat.requestChat(branchId, in);
                    break;
                }

                case "2": {
                    chat.openMyChat(in);
                    break;
                }

                case "3": {
                    Vector<String[]> callbacks = chat.getCallbacks();
                    if (callbacks.isEmpty()) {
                        System.out.println("Nobody is waiting for you call");
                        break;
                    }
                    int i = 1;
                    System.out.println();
                    for (String[] callback : callbacks) {
                        System.out.println(i++ + ". " + callback[1] + " (branch " + callback[2] + ")");
                    }
                    System.out.print("Who? ");
                    int who;
                    try {
                        who = Integer.parseInt(in.nextLine().trim());
                    }
                    catch (NumberFormatException e) {
                        System.out.println("Please type a number");
                        break;
                    }

                    if (who < 1 || who > callbacks.size()) {
                        System.out.println("Number out of range, please pick from the list");
                        break;
                    }
                    chat.callBack(callbacks.get(who-1) , in);
                    break;
                }

                case "4": {
                    if (chat.isManager()) {chat.listChats();}
                    else {System.out.println("No such option");}
                    break;
                }

                case "5": {
                    if (chat.isManager()) {
                        System.out.print("Chat number: ");
                        int chatId;
                        try {
                            chatId = Integer.parseInt(in.nextLine().trim());
                        }
                        catch (NumberFormatException e) {
                            System.out.println("Please type a number");
                            break;
                        }
                        chat.joinChat(chatId, in);
                    }
                    else {System.out.println("No such option");}
                    break;
                }
                
                default: {
                    System.out.println("No such option");
                    break;
                }
            }
        }
    }
}
