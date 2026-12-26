package store.part_6_chat;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import java.util.Vector;

import store.common.Employee;
import store.common.Protocol;
import store.common.Role;
import store.common.StoreException;
import store.part_1_client.ClientConnection;
import store.part_1_client.ClientMain;
import store.part_1_client.PushListener;

/** The chat side of one client program: its listener, its current chat and its talks with the server. Singleton. */
public class ChatClient {
    private static ChatClient instance;

    private Employee me;
    private boolean started;
    private ChatRoom room;   // the current chat, or null
    private final Vector<String[]> callbacks = new Vector<String[]>();   // each {number, name, branch}
    private int waitingBranch;   // the branch my waiting request is for; 0 = none (may be out of date)

    private ChatClient() { }

    public static synchronized ChatClient getInstance() {
        if (instance == null) instance = new ChatClient();
        return instance;
    }

    /**
     * Starts the chat the first time it is called (ChatMenu.isAllowed calls it after login).
     * The lock only guards the flag: start() waits for the server, and a push may need this lock meanwhile.
     */
    public void startOnce() {
        synchronized (this) {
            if (started) return;
            started = true;
        }
        try {
            start();
        } catch (StoreException e) {
            System.out.println(e.getMessage());
        }
    }

    /** Opens my chat port, listens for chat pushes, and tells the server where I listen. */
    private void start() throws StoreException {
        me = ClientMain.getCurrentUser();
        int port = 9000 + me.getEmployeeNumber();
        ChatListener listener;
        try {
            listener = new ChatListener(port);
        } catch (IOException e) {
            throw new StoreException("The chat could not start: port " + port + " is already in use.");
        }
        startDaemon(listener);

        // listeners first: CHAT_READY itself may trigger a push (a waiting callback)
        ClientConnection.getInstance().addPushListener(Protocol.PUSH_CHAT_START, new PushListener() {
            public void onPush(String[] fields) {
                onChatStart(fields);
            }
        });
        ClientConnection.getInstance().addPushListener(Protocol.PUSH_CALLBACK, new PushListener() {
            public void onPush(String[] fields) {
                onCallback(fields);
            }
        });
        ClientConnection.getInstance().request(Protocol.CMD_CHAT_READY + "|" + port);
    }

    /**
     * PUSH|CHAT_START|chatId|withName|withBranchId: someone was matched with me and will connect.
     * Runs on the connection's reader thread: it must not call request(), or it would wait for itself.
     */
    private void onChatStart(String[] fields) {
        int chatId = Integer.parseInt(fields[2]);
        hostRoomFor(chatId);
        synchronized (this) {
            waitingBranch = 0;   // D3: being picked cancels my own waiting request
        }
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
        int waiting;
        synchronized (this) {
            waiting = waitingBranch;
        }
        if (waiting != 0 && waiting != branch) {
            System.out.println("You are waiting for branch " + waiting + ". A new request replaces it. Continue? (y/n)");
            String answer = in.nextLine().trim();
            if (!answer.equals("y")) {return;}
        }
        sendRequest(Protocol.CMD_CHAT_REQUEST + "|" + branch, branch, in);
    }

    /** Sends CHAT_REQUEST or CHAT_CALLBACK (same replies): CONNECTED means connect and chat, QUEUED means wait. */
    private void sendRequest(String requestLine, int branch, Scanner in) {
        String reply;
        try {
            reply = ClientConnection.getInstance().request(requestLine);
        } catch (StoreException e) {
            System.out.println(e.getMessage());
            return;
        }
        if (reply.equals("QUEUED")) {
            synchronized(this) {
                waitingBranch = branch;
            }
            System.out.println("Nobody is free in branch " + branch + " right now. You will get a notice when someone is.");
            return;
        }
        else {
            synchronized (this) {
                waitingBranch = 0;   // the server dropped any waiting request when it matched me
            }
            String[] splittedReply = reply.split("\\|");
            System.out.println("Connected with " + splittedReply[4] + " from branch " + splittedReply[5]);
            connectAndChat(Integer.parseInt(splittedReply[1]), splittedReply[2], Integer.parseInt(splittedReply[3]), in);
        }
    }

    /** PUSH|CALLBACK|employeeNumber|fullName|branchId: someone tried to reach me while I was busy. */
    private void onCallback(String[] fields) {
        String[] callback = {fields[2], fields[3], fields[4]};
        callbacks.add(callback);
        System.out.println("\n* " + fields[3] + " from branch " + fields[4] + " tried to reach you. Open Chat -> Call back");
    }

    /** A copy of the callbacks waiting for an answer, each {number, name, branch}. */
    public Vector<String[]> getCallbacks() {
        return new Vector<String[]>(callbacks);
    }

    /** Menu: CHAT_CALLBACK|number for one of the callbacks. If they are busy now, I wait for their branch (D9). */
    public void callBack(String[] callback, Scanner in) {
        callbacks.remove(callback);
        sendRequest(Protocol.CMD_CHAT_CALLBACK + "|" + callback[0], Integer.parseInt(callback[2]), in);
    }

    /** Menu (shift manager): CHAT_LIST, printed as "Chat 3: Avi, Dana". */
    public void listChats() {
        String reply;
        try {
            reply = ClientConnection.getInstance().request(Protocol.CMD_CHAT_LIST);
        }
        catch (StoreException e) {
            System.out.println("ERROR: " + e.getMessage());
            return;
        }
        if (reply.isEmpty()) {
            System.out.println("There are no open chats with your branch");
            return;
        }
        String[] records = reply.split(";");
        for (String record : records) {
            String[] split = record.split(",");
            System.out.print("Chat " + split[0] + ": ");
            System.out.print(split[1]);
            for (int i=2; i < split.length; i++) {
                System.out.print(", ");
                System.out.print(split[i]);
            }
            System.out.print("\n");

        }
    }

    /** Menu (shift manager): CHAT_JOIN|chatId, then connect to the host like a guest. */
    public void joinChat(int chatId, Scanner in) {
        String reply;
        try {
            reply = ClientConnection.getInstance().request(Protocol.CMD_CHAT_JOIN + "|" + chatId);
        }
        catch (StoreException e) {
            System.out.println(e.getMessage());
            return;
        }
        String[] split = reply.split("\\|");
        connectAndChat(chatId, split[0], Integer.parseInt(split[1]), in);
    }

    /** True if the logged-in user is a shift manager (the only role that may list and join chats). */
    public boolean isManager() {
        return me.getRole() == Role.SHIFT_MANAGER;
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
            startDaemon(p);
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

    /** Daemon threads do not keep the program alive, so exiting the client needs no chat clean-up. */
    static void startDaemon(Runnable r) {
        Thread t = new Thread(r);
        t.setDaemon(true);
        t.start();
    }

    /** CHAT_LEAVE|chatId. An error only means the server already freed me (D10), so it is ignored. */
    private void sendLeave(int chatId) {
        try {
            ClientConnection.getInstance().request(Protocol.CMD_CHAT_LEAVE + "|" + chatId);
        } catch (StoreException e) {
            // already free
        }
    }
}
