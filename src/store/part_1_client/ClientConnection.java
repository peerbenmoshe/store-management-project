package store.part_1_client;

import store.common.Protocol;
import store.common.StoreException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Vector;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * מנהל את חיבור הרשת של הלקוח אל השרת (Singleton + תבנית Observer עבור הודעות PUSH).
 * מפעיל חוט רקע שמאזין לשרת כל הזמן, כך שהלקוח יכול לשלוח בקשות ולקבל עדכונים בו-זמנית.
 */
public class ClientConnection {
    private static ClientConnection instance;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Thread listenerThread;
    private volatile boolean connected;

    // תור שמעביר תשובות רגילות (OK / ERROR) מחוט ההאזנה אל החוט של התפריט
    private final ArrayBlockingQueue<String> replyQueue = new ArrayBlockingQueue<>(10);
    // מפה של מאזינים להודעות PUSH לפי סוג ההודעה
    private final HashMap<String, Vector<PushListener>> pushListeners = new HashMap<>();

    private ClientConnection() {
    }

    /**
     * מחזיר את המופע היחיד של החיבור בצד הלקוח.
     */
    public static synchronized ClientConnection getInstance() {
        if (instance == null) {
            instance = new ClientConnection();
        }
        return instance;
    }

    /**
     * יוצר מופע חיבור נפרד עבור בדיקות אוטומטיות בלבד
     * (כדי שנוכל להריץ כמה לקוחות במקביל בתוך אותה תוכנית בדיקה).
     */
    public static ClientConnection createTestInstance() {
        return new ClientConnection();
    }

    /**
     * מתחבר לשרת ומפעיל את חוט ההאזנה ברקע.
     */
    public synchronized void connect(String host, int port) throws IOException {
        if (connected) {
            return;
        }
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        connected = true;

        listenerThread = new Thread(this::listenerLoop, "ClientListenerThread");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    /**
     * מחזיר true אם הלקוח מחובר כרגע לשרת.
     */
    public boolean isConnected() {
        return connected;
    }

    /**
     * שולח שורת פקודה אחת לשרת וממתין לתשובה.
     * מחזיר את הטקסט שאחרי "OK|", או זורק StoreException אם התקבלה תשובת "ERROR|".
     */
    public synchronized String request(String line) throws StoreException {
        if (!connected) {
            throw new StoreException("Not connected to server");
        }

        replyQueue.clear();
        out.println(line);

        try {
            String reply = replyQueue.poll(10, TimeUnit.SECONDS);
            if (reply == null) {
                throw new StoreException("Server did not respond in time");
            }
            if (reply.startsWith(Protocol.OK + Protocol.DELIM)) {
                return reply.substring((Protocol.OK + Protocol.DELIM).length());
            }
            if (reply.equals(Protocol.OK)) {
                return "";
            }
            if (reply.startsWith(Protocol.ERROR + Protocol.DELIM)) {
                throw new StoreException(reply.substring((Protocol.ERROR + Protocol.DELIM).length()));
            }
            throw new StoreException("Unexpected server reply: " + reply);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new StoreException("Request was interrupted");
        }
    }

    /**
     * רושם מאזין שיופעל בכל פעם שתגיע הודעת PUSH מהסוג המבוקש (למשל STOCK או CHAT).
     */
    public void addPushListener(String type, PushListener listener) {
        if (type == null || listener == null) {
            return;
        }
        String key = type.trim().toUpperCase();
        synchronized (pushListeners) {
            Vector<PushListener> list = pushListeners.get(key);
            if (list == null) {
                list = new Vector<>();
                pushListeners.put(key, list);
            }
            list.add(listener);
        }
    }

    /**
     * מנתק את הלקוח וסוגר את ה-Socket בצורה מסודרת.
     */
    public synchronized void disconnect() {
        connected = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }

    // לולאת חוט ההאזנה: ממיינת כל שורה שמגיעה מהשרת בין PUSH לבין תשובה רגילה
    private void listenerLoop() {
        try {
            String line;
            while (connected && (line = in.readLine()) != null) {
                if (line.startsWith(Protocol.PUSH + Protocol.DELIM)) {
                    dispatchPush(line);
                } else {
                    replyQueue.offer(line);
                }
            }
        } catch (IOException ignored) {
        } finally {
            connected = false;
            replyQueue.offer(Protocol.ERROR + Protocol.DELIM + "Connection to server lost");
        }
    }

    // מפעיל את כל המאזינים הרשומים לסוג ה-PUSH שהתקבל
    private void dispatchPush(String line) {
        String[] fields = Protocol.split(line);
        if (fields.length < 2) {
            return;
        }
        String type = fields[1].toUpperCase();

        Vector<PushListener> snapshot = null;
        synchronized (pushListeners) {
            Vector<PushListener> registered = pushListeners.get(type);
            if (registered != null && !registered.isEmpty()) {
                snapshot = new Vector<>(registered);
            }
        }

        if (snapshot != null) {
            for (PushListener listener : snapshot) {
                listener.onPush(fields);
            }
        } else {
            // אם לא נרשם מאזין מיוחד - מדפיס מיד לקונסול
            System.out.println("\n[PUSH " + type + "] " + line);
        }
    }
}
