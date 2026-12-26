package store.part_6_chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;

/** One direct connection to another client's chat. Reads that client's lines on its own thread. */
public class PeerConnection implements Runnable {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintStream out;
    private ChatRoom room;   // null for a connection I accepted, until its HELLO says which chat

    /** room is null when the listener accepted the connection: the HELLO line picks the room. */
    public PeerConnection(Socket socket, ChatRoom room) throws IOException {
        this.socket = socket;
        this.room = room;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintStream(socket.getOutputStream(), true);
    }

    /** Sends one line to the other client. synchronized so two threads never mix their lines. */
    public synchronized void send(String line) {
        out.println(line);
    }

    /** Reads lines until the other side closes the connection, and hands each one to the room. */
    public void run() {
        try {
            String line = in.readLine();
            if (room == null) {
                room = findRoom(line);
                if (room == null) {
                    close();
                    return;
                }
                room.addConnection(this);
            }
            while (line != null) {
                room.onLine(this, line);
                line = in.readLine();
            }
        }
        catch (IOException e) {
            // the connection broke: handled below like a normal close
        }
        close();
        if (room != null) {
            room.onDisconnect(this);
        }
    }

    /** The first line of an accepted connection must be HELLO|chatId|name|branchId. Returns its room, or null. */
    private ChatRoom findRoom(String hello) {
        if (hello == null || !hello.startsWith("HELLO|")) {return null;}
        else {
            try {
                int chatId = Integer.parseInt(hello.split("\\|")[1]);
                return ChatClient.getInstance().hostRoomFor(chatId);
            }
            catch (NumberFormatException e) {
                return null;
            }
        }
    }

    /** Closes the connection; the reading thread's readLine then ends. */
    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            // already closed
        }
    }
}
