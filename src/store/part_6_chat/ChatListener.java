package store.part_6_chat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Vector;

/** The client's own chat ServerSocket: waits for other clients to connect directly. Runs on its own thread. */
public class ChatListener implements Runnable {
    private final ServerSocket serverSocket;
    private final Vector<PeerConnection> connections;

    /** Opens the port now, so a port that is taken fails here and not inside the thread. */
    public ChatListener(int port, Vector<PeerConnection> connections) throws IOException {
        this.serverSocket = new ServerSocket(port);
        this.connections = connections;
    }

    /** Accepts connections until close() is called. */
    public void run() {
        try {
            Socket s;
            while (true) {
                s = serverSocket.accept();
                PeerConnection pC = new PeerConnection(s);
                connections.add(pC);
                System.out.println("Someone connected");
                Thread t = new Thread(pC);
                t.start();
            }
        }
        catch (IOException e) {
            return;
        }
    }

    /** Stops accepting: accept() throws, and run() ends. */
    public void close() {
        try {
            serverSocket.close();
        } catch (IOException e) {
            // already closed
        }
    }
}
