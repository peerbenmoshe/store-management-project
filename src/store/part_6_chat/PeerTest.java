package store.part_6_chat;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

/**
 * Clients chatting directly through a ChatRoom, without the server. Run in three terminals:
 *   java -cp out store.part_6_chat.PeerTest Avi 9201                    (host: only listens)
 *   java -cp out store.part_6_chat.PeerTest Dana 9101 localhost 9201    (guest: connects to the host)
 *   java -cp out store.part_6_chat.PeerTest Yossi 9202 localhost 9201   (joins later, gets the history)
 * Type lines; /exit quits.
 */
public class PeerTest {

    public static void main(String[] args) throws IOException {
        String name = args[0];
        int myPort = Integer.parseInt(args[1]);
        boolean host = args.length == 2;
        ChatRoom room = new ChatRoom(1, name, host);

        ChatListener listener = new ChatListener(myPort, room);
        new Thread(listener).start();
        System.out.println(name + " listens on port " + myPort + (host ? " (host)" : ""));

        if (!host) {
            Socket s = new Socket(args[2], Integer.parseInt(args[3]));
            PeerConnection peer = new PeerConnection(s, room);
            room.addConnection(peer);
            new Thread(peer).start();
            peer.send("HELLO|1|" + name + "|0");
            System.out.println("Connected to " + args[2] + ":" + args[3]);
        }

        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.print(">> ");
            String text = in.nextLine();
            if (text.equals("/exit")) break;
            room.sendMine(text);
        }

        listener.close();
        room.closeAll();
    }
}
