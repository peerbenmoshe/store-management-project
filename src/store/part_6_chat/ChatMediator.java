package store.part_6_chat;

import java.util.HashMap;

import store.common.Employee;
import store.part_1_server.ClientHandler;

/**
 * Mediator: decides who chats with whom and hands out addresses; the text goes client to client.
 * All shared data is used only inside this object's lock.
 */
public class ChatMediator {
    private static ChatMediator instance;

    private final HashMap<Integer, ChatUser> users = new HashMap<Integer, ChatUser>();       // by employee number
    private final HashMap<Integer, ChatSession> sessions = new HashMap<Integer, ChatSession>(); // by chatId
    private int nextChatId = 1;

    private ChatMediator() { }

    public static synchronized ChatMediator getInstance() {
        if (instance == null) instance = new ChatMediator();
        return instance;
    }

    /** Called by Part 2 after login. The user stays OFFLINE until CHAT_READY. */
    public synchronized void userOnline(Employee e) {
        ChatUser user = new ChatUser(e);
        users.put(e.getEmployeeNumber(), user);
    }

    /** Called by Part 2 before logout or on disconnect. */
    public synchronized void userOffline(Employee e) {
        users.remove(e.getEmployeeNumber());
    }

    /** CHAT_READY|port: stores where the client listens and makes the user FREE. */
    public synchronized void chatReady(ClientHandler client, int port) {
        Employee employee = client.getEmployee();
        if (employee == null) return;
        ChatUser user = users.get(employee.getEmployeeNumber());
        if (user == null) return;
        if (!(user.getState() instanceof OfflineState)) return;
        user.setHandler(client);
        user.setHost(client.getRemoteHost());
        user.setPort(port);
        user.setState(new FreeState());
    }

    /** For tests: the user's state name, or NONE if they have no record. */
    public synchronized String getStateName(int employeeNumber) {
        ChatUser user = users.get(employeeNumber);
        if (user == null) return "NONE";
        return user.getState().getName();
    }
}
