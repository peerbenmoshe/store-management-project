package store.part_6_chat;

import store.part_1_server.ClientHandler;

/** A push collected inside the mediator's lock, to be sent after the lock is released. */
public class OutgoingMessage {
    private final ClientHandler to;
    private final String line;

    public OutgoingMessage(ClientHandler to, String line) {
        this.to = to;
        this.line = line;
    }

    public ClientHandler getTo() { return to; }

    public String getLine() { return line; }
}
