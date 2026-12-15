package store.part_6_chat;

import store.common.Employee;
import store.part_1_server.ClientHandler;

/** The chat server's record of one online employee: how to reach them and their chat state. */
public class ChatUser {
    private final Employee employee;
    private ClientHandler handler;
    private String host;
    private int port;
    private ChatState state;
    private ChatSession session;

    /** Starts OFFLINE: not reachable until the client sends CHAT_READY. */
    public ChatUser(Employee employee) {
        this.employee = employee;
        this.state = new OfflineState();
    }

    public Employee getEmployee() { return employee; }

    public ClientHandler getHandler() { return handler; }

    public void setHandler(ClientHandler handler) { this.handler = handler; }

    public String getHost() { return host; }

    public void setHost(String host) { this.host = host; }

    public int getPort() { return port; }

    public void setPort(int port) { this.port = port; }

    public ChatState getState() { return state; }

    public void setState(ChatState state) { this.state = state; }

    public ChatSession getSession() { return session; }

    public void setSession(ChatSession session) { this.session = session; }
}
