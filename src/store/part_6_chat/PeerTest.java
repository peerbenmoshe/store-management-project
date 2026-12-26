package store.part_6_chat;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import java.util.Vector;

/**
 * Two clients chatting directly, without the server. Run in two terminals:
 *   java -cp out store.part_6_chat.PeerTest Dana 9101
 *   java -cp out store.part_6_chat.PeerTest Avi 9201 localhost 9101
 * The first one only listens; the second also connects to the first. Type lines; /exit quits.
 */
public class PeerTest {

    public static void main(String[] args) throws IOException {
        String name = args[0];
        int myPort = Integer.parseInt(args[1]);
        Vector<PeerConnection> connections = new Vector<PeerConnection>();

        ChatListener listener = new ChatListener(myPort, connections);
        new Thread(listener).start();
        System.out.println(name + " listens on port " + myPort);

        if (args.length == 4) {
            Socket s = new Socket(args[2], Integer.parseInt(args[3]));
            PeerConnection peer = new PeerConnection(s);
            connections.add(peer);
            new Thread(peer).start();
            System.out.println("Connected to " + args[2] + ":" + args[3]);
        }

        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.print(">> ");
            String text = in.nextLine();
            if (text.equals("/exit")) break;
            synchronized (connections) {
                for (PeerConnection p : connections) {
                    p.send("MSG|" + name + "|" + text);
                }
            }
        }

        listener.close();
        synchronized (connections) {
            for (PeerConnection p : connections) {
                p.close();
            }
        }
    }
}
