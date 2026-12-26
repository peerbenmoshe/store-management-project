package store.part_6_chat;

import java.time.LocalDateTime;
import java.util.Vector;

import store.common.ChatMessage;

/**
 * Client-side mediator for one chat. Connections never talk to each other: every line goes
 * through the room. On the host, the room forwards each message to everyone else.
 */
public class ChatRoom {
    private final int chatId;
    private final String myName;
    private final boolean host;
    private final Vector<PeerConnection> connections = new Vector<PeerConnection>();
    private final Vector<ChatMessage> history = new Vector<ChatMessage>();

    public ChatRoom(int chatId, String myName, boolean host) {
        this.chatId = chatId;
        this.myName = myName;
        this.host = host;
    }

    public int getChatId() { return chatId; }

    public boolean isHost() { return host; }

    public synchronized void addConnection(PeerConnection c) {
        connections.add(c);
    }

    /** The user typed a line: keep it and send it to everyone connected. An empty line is ignored. */
    public void sendMine(String text) {
        text = clean(text);
        if (text.isEmpty()) return;
        Vector<PeerConnection> targets;
        synchronized (this) {
            ChatMessage message = new ChatMessage(myName, text, LocalDateTime.now());
            history.add(message);
            targets = new Vector<PeerConnection>(connections);
        }
        sendTo(targets, "MSG|" + myName + "|" + text);
    }

    /** A line arrived on one connection. Runs on that connection's reader thread. */
    public void onLine(PeerConnection from, String line) {
        String[] fields = line.split("\\|");
        Vector<String> toNewOne = new Vector<String>();               // history for a joiner
        Vector<PeerConnection> others = new Vector<PeerConnection>(); // who gets 'forward'
        String forward = null;
        synchronized (this) {
            if (fields[0].equals("MSG") && fields.length >= 3) {
                ChatMessage message = new ChatMessage(fields[1], fields[2], LocalDateTime.now());
                history.add(message);
                show("<< " + fields[1] + ": " + fields[2]);
                if (this.host) {
                    forward = line;
                    for (PeerConnection pC : connections) {
                        if (pC != from) {others.add(pC);}
                    }
                }
            } 
            else if (fields[0].equals("HELLO") && fields.length >= 3) {
                // HELLO|chatId|name|branchId
                show("* " + fields[2] + " connected.");
                if (this.host) {
                    for (ChatMessage message : history) {
                        String m = "MSG|" + message.getFromName() + "|" + message.getText();
                        toNewOne.add(m);
                    }
                    forward = "JOINED|" + fields[2];
                    for (PeerConnection pC : connections) {
                        if (pC != from) {others.add(pC);}
                    }
                }
            } 
            else if (fields[0].equals("JOINED") && fields.length >= 2) {
                show("* " + fields[1] + " joined the chat.");
            }
        }
        for (String h : toNewOne) {
            from.send(h);
        }
        if (forward != null) {
            sendTo(others, forward);
        }
    }

    /** A connection closed. For now it is only forgotten; step 3 decides when the chat ends. */
    public synchronized void onDisconnect(PeerConnection c) {
        connections.remove(c);
        show("* A connection closed.");
    }

    /**
     * Prints a line that arrived while the user may be typing: on a new line, then a fresh prompt.
     * One print call, so lines from two reader threads never mix.
     */
    private void show(String text) {
        System.out.print("\n" + text + "\n>> ");
    }

    /** Typed text may not contain |, ; or , (they separate protocol fields), so they become spaces. */
    private static String clean(String text) {
        return text.replace('|', ' ').replace(';', ' ').replace(',', ' ').trim();
    }

    /** A copy of the messages so far, for CHAT_SAVE. */
    public synchronized Vector<ChatMessage> getHistory() {
        return new Vector<ChatMessage>(history);
    }

    /** Closes every connection (when leaving the chat). */
    public void closeAll() {
        Vector<PeerConnection> copy;
        synchronized (this) {
            copy = new Vector<PeerConnection>(connections);
        }
        for (PeerConnection c : copy) {
            c.close();
        }
    }

    /** Sends one line to each target. Call only after the lock is released. */
    private void sendTo(Vector<PeerConnection> targets, String line) {
        for (PeerConnection c : targets) {
            c.send(line);
        }
    }
}
