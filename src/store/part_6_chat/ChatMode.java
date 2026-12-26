package store.part_6_chat;

import java.util.Scanner;

/** The chat screen: reads what the user types until they leave or the chat ends. */
public class ChatMode {

    /**
     * Runs on the main thread. Returns when the user typed /exit or the chat ended.
     * The caller then sends CHAT_LEAVE.
     */
    public static void run(ChatRoom room, Scanner in) {
        System.out.println("You are in the chat. Type a message and press Enter. /save saves the chat, /exit leaves.");
        room.enter();
        while (true) {
            System.out.print(">> ");
            String line = in.nextLine();
            if (room.isEnded()) {return;}
            if (line.equals("/exit")) {
                room.leave();
                return;
            }
            if (line.equals("/save")) {
                System.out.println("Would send: " + room.getSaveLine());
            }
            else {
                room.sendMine(line);
            }
        }
    }
}
