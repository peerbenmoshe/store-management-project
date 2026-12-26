package store.part_6_chat;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

import store.common.Employee;
import store.common.StoreException;
import store.part_1_client.ClientConnection;
import store.part_1_client.ClientMain;
import store.part_1_client.PushListener;

/** The chat side of one client program: its listener, its current chat and its talks with the server. Singleton. */
public class ChatClient {
    private static ChatClient instance;

    private Employee me;
    private ChatListener listener;
    private ChatRoom room;   // the current chat, or null

    private ChatClient() { }

    public static synchronized ChatClient getInstance() {
        if (instance == null) instance = new ChatClient();
        return instance;
    }

    /**
     * Right after login: opens my chat port, listens for chat pushes, and tells the server
     * where I listen. Proposed Team API addition: Part 1's client calls it after a login.
     */
    public void start() throws StoreException {
        me = ClientMain.getCurrentUser();
        int port = 9000 + me.getEmployeeNumber();
        try {
            listener = new ChatListener(port);
        } catch (IOException e) {
            throw new StoreException("The chat could not start: port " + port + " is already in use.");
        }
        new Thread(listener).start();

        // listeners first: CHAT_READY itself may trigger a push (a waiting callback)
        ClientConnection.getInstance().addPushListener("CHAT_START", new PushListener() {
            public void onPush(String[] fields) {
                onChatStart(fields);
            }
        });
        ClientConnection.getInstance().request("CHAT_READY|" + port);
    }

    /** On exit: leave any chat and close my chat port. */
    public void stop() {
        ChatRoom r;
        synchronized (this) {
            r = room;
            room = null;
        }
        if (r != null && !r.isEnded()) {
            r.leave();
            sendLeave(r.getChatId());
        }
        if (listener != null) {
            listener.close();
        }
    }

    /**
     * PUSH|CHAT_START|chatId|withName|withBranchId: someone was matched with me and will connect.
     * Runs on the connection's reader thread: it must not call request(), or it would wait for itself.
     */
    private void onChatStart(String[] fields) {
        int chatId = Integer.parseInt(fields[2]);
        hostRoomFor(chatId);
        System.out.println("\n* " + fields[3] + " from branch " + fields[4] + " started a chat with you. Open Chat > Go to my chat");
    }

    /**
     * The room for CHAT_START or an incoming HELLO, whichever comes first: the current chat,
     * or a new one where I am the host. Null if I am in a different chat.
     */
    public synchronized ChatRoom hostRoomFor(int chatId) {
        if (room != null && !room.isEnded()) {
            if (room.getChatId() == chatId) {return room;}
            else {return null;}
        }
        room = new ChatRoom(chatId, me.getFullName(), true);
        return room;
    }

    /** Menu: CHAT_REQUEST|branch. On CONNECTED, connects and chats; returns when the chat is over. */
    public void requestChat(int branch, Scanner in) {
        String reply;
        try {
            reply = ClientConnection.getInstance().request("CHAT_REQUEST|" + branch);
        } catch (StoreException e) {
            System.out.println(e.getMessage());
            return;
        }
        if (reply.equals("QUEUED")) {
            System.out.println("Nobody is free in branch " + branch + " right now. You will get a notice when some is");
            return;
        }
        else {
            String[] splittedReply = reply.split("\\|");
            System.out.println("Connected with " + splittedReply[4] + " from branch " + splittedReply[5]);
            connectAndChat(Integer.parseInt(splittedReply[1]), splittedReply[2], Integer.parseInt(splittedReply[3]), in);
        }
    }

    /** Menu: open the chat someone started with me (the host's way in). */
    public void openMyChat(Scanner in) {
        ChatRoom r;
        synchronized (this) {
            r = room;
        }
        if (r == null || r.isEnded()) {
            System.out.println("You have no open chat.");
            return;
        }
        chatThenLeave(r, in);
    }

    /** Connects to the chat's host as a guest, says HELLO, then chats. */
    private void connectAndChat(int chatId, String host, int port, Scanner in) {
        ChatRoom r = new ChatRoom(chatId, me.getFullName(), false);
        try {
            Socket s = new Socket(host, port);
            PeerConnection p = new PeerConnection(s, r);
            r.addConnection(p);
            new Thread(p).start();
            p.send("HELLO|" + chatId + "|" + me.getFullName() + "|" + me.getBranchId());
        } catch (IOException e) {
            System.out.println("Could not connect to the chat.");
            sendLeave(chatId);   // so the server frees both of us
            return;
        }
        synchronized (this) {
            room = r;
        }
        chatThenLeave(r, in);
    }

    /** Runs chat mode, then tells the server I left and forgets the room. */
    private void chatThenLeave(ChatRoom r, Scanner in) {
        ChatMode.run(r, in);
        sendLeave(r.getChatId());
        synchronized (this) {
            if (room == r) room = null;
        }
    }

    /** CHAT_LEAVE|chatId. An error only means the server already freed me (D10), so it is ignored. */
    private void sendLeave(int chatId) {
        try {
            ClientConnection.getInstance().request("CHAT_LEAVE|" + chatId);
        } catch (StoreException e) {
            // already free
        }
    }
}
