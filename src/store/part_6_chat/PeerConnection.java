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

    public PeerConnection(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintStream(socket.getOutputStream(), true);
    }

    /** Sends one line to the other client. synchronized so two threads never mix their lines. */
    public synchronized void send(String line) {
        out.println(line);
    }

    /** Reads lines until the other side closes the connection. */
    public void run() {
        try {
            String line = in.readLine();
            while (line != null) {
                System.out.println("<< " + line);
                line = in.readLine();
            }
        }
        catch (IOException e) {
            System.out.println("Connection broke");
            close();
        }
        System.out.println("The other side left the chat");
        close();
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
