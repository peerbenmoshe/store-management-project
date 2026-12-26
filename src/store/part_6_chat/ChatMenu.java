package store.part_6_chat;

import java.util.Scanner;

import store.common.Role;
import store.part_1_client.MenuSection;

/** The "Chat" section of the client's main menu. */
public class ChatMenu implements MenuSection {

    public String getTitle() { return "Chat"; }

    /** Every logged-in employee may chat. */
    public boolean isAllowed(Role role, boolean admin) { return true; }

    public void run(Scanner in) {
        ChatClient chat = ChatClient.getInstance();
        while (true) {
            System.out.println("\n=== Chat ===");
            System.out.println("1. Chat with a branch");
            System.out.println("2. Go to my chat");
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
                
                default: {
                    System.out.println("No such option");
                    break;
                }
            }
        }
    }
}
