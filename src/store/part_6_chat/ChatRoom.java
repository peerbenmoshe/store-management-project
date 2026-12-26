package store.part_6_chat;

import java.time.LocalDateTime;
import java.util.Vector;

import store.common.ChatMessage;
import store.common.Protocol;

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
    private boolean leaving;   // I left: my own connections closing is not news
    private boolean ended;     // the chat is over; chat mode returns at the next Enter
    private boolean visible;   // the user is in chat mode; until then messages wait in the history

    public ChatRoom(int chatId, String myName, boolean host) {
        this.chatId = chatId;
        this.myName = myName;
        this.host = host;
    }

    public int getChatId() { return chatId; }

    public boolean isHost() { return host; }

    public synchronized boolean isEnded() { return ended; }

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
        PeerConnection toClose = null;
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
                show("* " + fields[2] + " joined the chat.");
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
            else if (fields[0].equals("BYE") && fields.length >= 2) {
                // BYE|name: the one at the other end of 'from' is leaving.
                show("* "+ fields[1] + " left the chat");
                connections.remove(from);
                toClose = from;
                if (host) {
                    forward = "LEFT|" + fields[1];
                    for (PeerConnection pC : connections) {
                        if (pC != from) {others.add(pC);}
                    }
                }
                checkEnded();
            }
            else if (fields[0].equals("LEFT") && fields.length >= 2) {
                // LEFT|name: the host tells the guests that another guest left.
                show("* " + fields[1] + " left the chat");
            }
        }
        if (toClose != null) {
            toClose.close();
        }
        for (String h : toNewOne) {
            from.send(h);
        }
        if (forward != null) {
            sendTo(others, forward);
        }
    }

    /** A connection closed: after a BYE (already handled), because I left, or because the other side crashed. */
    public synchronized void onDisconnect(PeerConnection c) {
        if (leaving) {return;}
        if (!connections.remove(c)) {return;}
        show("* Someone left the chat");
        checkEnded();
    }

    /** D5 on the client: when nobody is left at the other end, the chat is over. Call only inside the lock. */
    private void checkEnded() {
        if (ended == false && connections.isEmpty()) {
            ended = true;
            show("* The chat has ended. Press Enter to go back");
        }
    }

    /** /exit: say BYE to everyone and close the connections. */
    public void leave() {
        Vector<PeerConnection> copy;
        synchronized (this) {
            leaving = true;
            ended = true;
            copy = new Vector<PeerConnection>(connections);
        }
        sendTo(copy, "BYE|" + myName);
        for (PeerConnection pC : copy) {
            pC.close();
        }
    }

    /** CHAT_SAVE|chatId|time,fromName,text;... built from the history. */
    public synchronized String getSaveLine() {
        StringBuilder sb = new StringBuilder();
        sb.append(Protocol.CMD_CHAT_SAVE + "|").append(chatId).append("|");
        for (ChatMessage message : history) {
            sb.append(message.toLine()).append(";");
        }
        return sb.toString();
    }

    /**
     * Prints a line that arrived while the user may be typing: on a new line, then a fresh prompt.
     * One print call, so lines from two reader threads never mix. Outside chat mode only notices print.
     */
    private void show(String text) {
        if (visible) {
            System.out.print("\n" + text + "\n>> ");
        } else if (text.startsWith("*")) {
            System.out.println("\n" + text);
        }
    }

    /** Chat mode starts: print what was said so far, then print new lines as they come. */
    public synchronized void enter() {
        for (ChatMessage m : history) {
            System.out.println("<< " + m.getFromName() + ": " + m.getText());
        }
        visible = true;
    }

    /** Typed text may not contain |, ; or , (they separate protocol fields), so they become spaces. */
    private static String clean(String text) {
        return text.replace('|', ' ').replace(';', ' ').replace(',', ' ').trim();
    }

    /** Sends one line to each target. Call only after the lock is released. */
    private void sendTo(Vector<PeerConnection> targets, String line) {
        for (PeerConnection c : targets) {
            c.send(line);
        }
    }
}
